package vip.changpeng.myi18n.domain.release.service.snapshot;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotArtifactPort;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotCodecPort;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.domain.release.model.valobj.ArtifactRefVO;
import vip.changpeng.myi18n.domain.release.model.valobj.ShardRefVO;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotBuildResultVO;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotManifestVO;
import vip.changpeng.myi18n.domain.release.service.ISnapshotBuildService;
import vip.changpeng.myi18n.domain.shared.model.valobj.LocaleTagVO;
import vip.changpeng.myi18n.domain.shared.model.valobj.ShardBucketRule;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.GZIPOutputStream;

/**
 * 快照构建：按 (namespace, locale, bucket) 流式生成分片，产物按 sha256 内容寻址，最后写 manifest。
 */
@Service
public class SnapshotBuildServiceImpl implements ISnapshotBuildService {

    private static final int DEFAULT_MAX_SHARD_KEYS = 5000;
    private static final long DEFAULT_MAX_SHARD_BYTES = 524_288L;

    @Resource
    private ISnapshotCodecPort codecPort;
    @Resource
    private ISnapshotArtifactPort artifactPort;

    @Override
    public SnapshotBuildResultVO build(ReleaseValidateCommandEntity command, long version) {
        String defaultLocale = command.getDefaultLocale();
        int maxShardKeys = command.getMaxShardKeys() == null || command.getMaxShardKeys() <= 0
                ? DEFAULT_MAX_SHARD_KEYS : command.getMaxShardKeys();
        long maxShardBytes = command.getMaxShardBytes() == null || command.getMaxShardBytes() <= 0
                ? DEFAULT_MAX_SHARD_BYTES : command.getMaxShardBytes();
        boolean materializeFallback = !Boolean.FALSE.equals(command.getMaterializeFallback());

        List<String> nsTags = new ArrayList<>();
        Map<String, String> namespaceMissingPolicies = new LinkedHashMap<>();
        Map<String, Boolean> embeddedMarkerNamespaces = new LinkedHashMap<>();
        if (command.getNamespaces() != null) {
            for (NamespaceAggregate ns : command.getNamespaces()) {
                if (ns != null && ns.getNamespace() != null && !Boolean.FALSE.equals(ns.getEnabled())) {
                    nsTags.add(ns.getNamespace());
                    namespaceMissingPolicies.put(ns.getNamespace(),
                            ns.getMissingPolicy() == null ? "DEFAULT_LOCALE" : ns.getMissingPolicy().name());
                    embeddedMarkerNamespaces.put(ns.getNamespace(), Boolean.TRUE.equals(ns.getEmbeddedMarkerEnabled()));
                }
            }
        }
        LocaleRegistryAggregate registry = command.getLocaleRegistry();
        List<String> localeTags = registry == null ? List.of() : registry.enabledTags();

        Map<String, List<KeyAggregate>> keysByNs = new LinkedHashMap<>();
        for (String ns : nsTags) {
            keysByNs.put(ns, new ArrayList<>());
        }
        int keyCount = 0;
        if (command.getKeys() != null) {
            for (KeyAggregate key : command.getKeys()) {
                List<KeyAggregate> list = keysByNs.get(key.getNamespace());
                if (list != null) {
                    list.add(key);
                    keyCount++;
                }
            }
        }
        Map<String, Integer> bucketCounts = new LinkedHashMap<>();
        for (Map.Entry<String, List<KeyAggregate>> e : keysByNs.entrySet()) {
            int buckets = ShardBucketRule.chooseBucketCount(
                    e.getValue().stream().map(KeyAggregate::getModule).toList(), maxShardKeys);
            bucketCounts.put(e.getKey(), buckets);
        }

        Map<String, List<String>> chains = new LinkedHashMap<>();
        for (String locale : localeTags) {
            chains.put(locale, buildChain(registry, locale, defaultLocale, localeTags));
        }

        List<ShardRefVO> shards = new ArrayList<>();
        for (String ns : nsTags) {
            List<KeyAggregate> keys = keysByNs.get(ns);
            if (keys.isEmpty()) {
                continue;
            }
            int bucketCount = bucketCounts.get(ns);
            for (String locale : localeTags) {
                List<String> lookup = materializeFallback ? chains.get(locale) : List.of(locale);
                Map<Integer, Map<String, String>> buckets = new TreeMap<>();
                for (KeyAggregate key : keys) {
                    TranslationEntity translation = pick(key, lookup);
                    if (translation == null) {
                        continue;
                    }
                    String template = translation.getFormat() == TranslationFormatEnumVO.PLAIN
                            ? escapePlain(translation.getValue()) : translation.getValue();
                    int bucket = ShardBucketRule.bucketOf(key.getModule(), bucketCount);
                    buckets.computeIfAbsent(bucket, b -> new TreeMap<>()).put(key.getFullKey(), template);
                }
                for (Map.Entry<Integer, Map<String, String>> entry : buckets.entrySet()) {
                    byte[] json = codecPort.serializeShard(ns, locale, entry.getKey(), entry.getValue());
                    byte[] gz = gzip(json);
                    if (gz.length > maxShardBytes) {
                        throw new AppException(ResponseCode.RELEASE_BUILD_FAILED,
                                "shard exceeds maxShardBytes(" + maxShardBytes + "): " + ns + "/" + locale
                                        + "/" + entry.getKey() + " bytes=" + gz.length);
                    }
                    String sha = sha256Hex(gz);
                    if (!artifactPort.blobExists(sha)) {
                        artifactPort.putBlob(sha, gz);
                    }
                    shards.add(ShardRefVO.builder()
                            .namespace(ns).locale(locale).bucket(entry.getKey())
                            .sha256(sha).keyCount(entry.getValue().size()).sizeBytes((long) gz.length)
                            .encoding("gzip").build());
                }
            }
        }

        RuleSetAggregate ruleSet = command.getRuleSet() == null
                ? RuleSetAggregate.builder().scope("default").build() : command.getRuleSet();
        ArtifactRefVO rulesRef = putBlobGz(codecPort.serializeRules(ruleSet));

        Map<String, ArtifactRefVO> mappingRefs = new LinkedHashMap<>();
        if (command.getMappingSets() != null) {
            for (MappingSetAggregate set : command.getMappingSets()) {
                if (set == null || Boolean.FALSE.equals(set.getEnabled())) {
                    continue;
                }
                mappingRefs.put(set.getId(), putBlobGz(codecPort.serializeMappingSet(set)));
            }
        }

        SnapshotManifestVO manifest = SnapshotManifestVO.builder()
                .schemaVersion(1)
                .version(version)
                .createdAt(LocalDateTime.now().toString())
                .defaultLocale(defaultLocale)
                .materializeFallback(materializeFallback)
                .locales(localeTags)
                .namespaces(nsTags)
                .bucketCounts(bucketCounts)
                .namespaceMissingPolicies(namespaceMissingPolicies)
                .embeddedMarkerNamespaces(embeddedMarkerNamespaces)
                .rules(rulesRef)
                .mappings(mappingRefs)
                .shards(shards)
                .build();
        byte[] manifestBytes = codecPort.serializeManifest(manifest);
        String checksum = sha256Hex(manifestBytes);
        artifactPort.putManifest(version, manifestBytes);

        return SnapshotBuildResultVO.builder()
                .manifestChecksum(checksum)
                .shardCount(shards.size())
                .keyCount(keyCount)
                .summaryJson(null)
                .shards(shards)
                .build();
    }

    private List<String> buildChain(LocaleRegistryAggregate registry, String locale, String defaultLocale,
                                    List<String> enabledTags) {
        Set<String> chain = new LinkedHashSet<>();
        chain.add(locale);
        Set<String> guard = new HashSet<>();
        LocaleEntity current = registry.find(locale).orElse(null);
        while (current != null && current.getFallback() != null && !current.getFallback().isBlank()
                && guard.add(current.getLocaleTag())) {
            chain.add(current.getFallback());
            current = registry.find(current.getFallback()).orElse(null);
        }
        for (LocaleTagVO tag : LocaleTagVO.parse(locale).fallbackChain()) {
            if (enabledTags.contains(tag.getTag())) {
                chain.add(tag.getTag());
            }
        }
        if (defaultLocale != null && enabledTags.contains(defaultLocale)) {
            chain.add(defaultLocale);
        }
        return List.copyOf(chain);
    }

    private TranslationEntity pick(KeyAggregate key, List<String> lookup) {
        if (key.getTranslations() == null) {
            return null;
        }
        for (String locale : lookup) {
            for (TranslationEntity t : key.getTranslations()) {
                if (locale.equals(t.getLocale())
                        && (t.getChannel() == null || t.getChannel().isBlank())
                        && (t.getTenant() == null || t.getTenant().isBlank())) {
                    return t;
                }
            }
        }
        return null;
    }

    private ArtifactRefVO putBlobGz(byte[] plain) {
        byte[] gz = gzip(plain);
        String sha = sha256Hex(gz);
        if (!artifactPort.blobExists(sha)) {
            artifactPort.putBlob(sha, gz);
        }
        return ArtifactRefVO.builder().sha256(sha).sizeBytes((long) gz.length).build();
    }

    static String escapePlain(String value) {
        return value.replace("\\", "\\\\").replace("{", "\\{").replace("}", "\\}");
    }

    static byte[] gzip(byte[] plain) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(32, plain.length / 2));
            try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
                gz.write(plain);
            }
            return out.toByteArray();
        } catch (Exception e) {
            throw new AppException(ResponseCode.RELEASE_BUILD_FAILED, "gzip failed: " + e.getMessage());
        }
    }

    static String sha256Hex(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
