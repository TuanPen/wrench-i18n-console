package vip.changpeng.myi18n.domain.release.service.snapshot;

import org.junit.jupiter.api.Test;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.DirectionEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyLifecycleEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyTypeEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.MissingPolicyEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotArtifactPort;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotCodecPort;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotBuildResultVO;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotManifestVO;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnapshotBuildServiceImplTest {

    @Test
    void shouldBuildShardsWithFallbackMaterializationAndPlainEscaping() throws Exception {
        StubArtifactPort port = new StubArtifactPort();
        SnapshotBuildServiceImpl service = newService(new StubCodec(), port);

        ReleaseValidateCommandEntity command = command(true);
        SnapshotBuildResultVO result = service.build(command, 7L);

        assertEquals(2, result.getShardCount());
        assertEquals(3, result.getKeyCount());
        assertEquals(64, result.getManifestChecksum().length());
        assertTrue(port.manifest.contains("version=7"), port.manifest);

        String zh = port.blobText("zh-CN");
        String en = port.blobText("en-US");
        assertTrue(zh.contains("order.items.summary=共 {n, plural, other {# 件商品}}"), zh);
        assertTrue(zh.contains("order.action.cancel=取消 \\{订单\\}"), zh);
        assertTrue(en.contains("order.action.cancel=Cancel order"), en);
        // en 缺失 ship.free，materializeFallback=true 时回落为默认语言文本
        assertTrue(en.contains("order.ship.free=包邮"), en);
        assertTrue(zh.contains("order.ship.free=包邮"), zh);
    }

    @Test
    void shouldNotMaterializeFallbackWhenDisabled() throws Exception {
        StubArtifactPort port = new StubArtifactPort();
        SnapshotBuildServiceImpl service = newService(new StubCodec(), port);

        SnapshotBuildResultVO result = service.build(command(false), 8L);

        assertEquals(2, result.getShardCount());
        String en = port.blobText("en-US");
        assertFalse(en.contains("order.ship.free"), en);
        assertTrue(en.contains("order.items.summary"), en);
    }

    @Test
    void shouldReuseExistingBlobsByContentAddress() throws Exception {
        StubArtifactPort port = new StubArtifactPort();
        SnapshotBuildServiceImpl service = newService(new StubCodec(), port);
        service.build(command(true), 7L);
        int blobsAfterFirst = port.blobs.size();
        service.build(command(true), 9L);
        // 同内容 shard/rules 命中 blobExists，不重复写；仅 manifest 覆盖
        assertEquals(blobsAfterFirst, port.blobs.size());
        assertTrue(port.manifest.contains("version=9"), port.manifest);
    }

    private static ReleaseValidateCommandEntity command(boolean materializeFallback) {
        LocaleRegistryAggregate registry = LocaleRegistryAggregate.builder().locales(List.of(
                LocaleEntity.builder().localeTag("zh-CN").enabled(true).direction(DirectionEnumVO.LTR).sort(1).build(),
                LocaleEntity.builder().localeTag("en-US").enabled(true).direction(DirectionEnumVO.LTR).sort(2).build()
        )).build();

        List<KeyAggregate> keys = List.of(
                key("order", "items", "summary", List.of(
                        translation("zh-CN", "共 {n, plural, other {# 件商品}}", TranslationFormatEnumVO.ICU),
                        translation("en-US", "{n, plural, one {# item} other {# items}}", TranslationFormatEnumVO.ICU))),
                key("order", "action", "cancel", List.of(
                        translation("zh-CN", "取消 {订单}", TranslationFormatEnumVO.PLAIN),
                        translation("en-US", "Cancel order", TranslationFormatEnumVO.PLAIN))),
                key("order", "ship", "free", List.of(
                        translation("zh-CN", "包邮", TranslationFormatEnumVO.PLAIN)))
        );

        return ReleaseValidateCommandEntity.builder()
                .scope("default")
                .defaultLocale("zh-CN")
                .materializeFallback(materializeFallback)
                .requireReviewed(false)
                .maxShardKeys(5000)
                .maxShardBytes(524288L)
                .keys(keys)
                .localeRegistry(registry)
                .namespaces(List.of(NamespaceAggregate.builder().namespace("order").enabled(true)
                        .missingPolicy(MissingPolicyEnumVO.DEFAULT_LOCALE).build()))
                .ruleSet(RuleSetAggregate.builder().scope("default").build())
                .mappingSets(List.of())
                .build();
    }

    private static KeyAggregate key(String ns, String module, String name, List<TranslationEntity> translations) {
        return KeyAggregate.builder()
                .namespace(ns).module(module).name(name).fullKey(ns + "." + module + "." + name)
                .keyType(KeyTypeEnumVO.UI).lifecycle(KeyLifecycleEnumVO.ACTIVE)
                .translations(translations)
                .build();
    }

    private static TranslationEntity translation(String locale, String value, TranslationFormatEnumVO format) {
        return TranslationEntity.builder().locale(locale).value(value).format(format).channel("").tenant("").build();
    }

    private static SnapshotBuildServiceImpl newService(ISnapshotCodecPort codec, ISnapshotArtifactPort port) throws Exception {
        SnapshotBuildServiceImpl service = new SnapshotBuildServiceImpl();
        inject(service, "codecPort", codec);
        inject(service, "artifactPort", port);
        return service;
    }

    private static void inject(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    static class StubArtifactPort implements ISnapshotArtifactPort {
        final Map<String, byte[]> blobs = new HashMap<>();
        String manifest;

        @Override
        public boolean blobExists(String sha256) {
            return blobs.containsKey(sha256);
        }

        @Override
        public void putBlob(String sha256, byte[] content) {
            blobs.put(sha256, content);
        }

        @Override
        public boolean manifestExists(long version) {
            return manifest != null;
        }

        @Override
        public void putManifest(long version, byte[] content) {
            manifest = new String(content, StandardCharsets.UTF_8);
        }

        @Override
        public byte[] getBlob(String sha256) {
            return blobs.get(sha256);
        }

        @Override
        public byte[] getManifest(long version) {
            return manifest == null ? null : manifest.getBytes(StandardCharsets.UTF_8);
        }

        String blobText(String localeMarker) {
            return blobs.values().stream().map(SnapshotBuildServiceImplTest::gunzip)
                    .filter(s -> s.contains("locale=" + localeMarker + "|"))
                    .findFirst().orElseThrow(() -> new IllegalStateException("blob not found for " + localeMarker));
        }
    }

    private static String gunzip(byte[] gz) {
        try (java.util.zip.GZIPInputStream in = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(gz))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** 测试用伪序列化：内容包含所有需要断言的字段；shard 文本带 locale= 与排序后的 entries */
    static class StubCodec implements ISnapshotCodecPort {
        @Override
        public byte[] serializeManifest(SnapshotManifestVO manifest) {
            StringBuilder sb = new StringBuilder("manifest|version=" + manifest.getVersion() + "|shards=" + manifest.getShards().size());
            for (var s : manifest.getShards()) {
                sb.append("|").append(s.getLocale()).append(":").append(s.getSha256());
            }
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public byte[] serializeShard(String namespace, String locale, int bucket, Map<String, String> entries) {
            StringBuilder sb = new StringBuilder("ns=" + namespace + "|locale=" + locale + "|bucket=" + bucket + "|");
            new TreeMap<>(entries).forEach((k, v) -> sb.append(k).append("=").append(v).append(";"));
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public byte[] serializeRules(RuleSetAggregate ruleSet) {
            return ("rules|scope=" + ruleSet.getScope() + "|count=" + ruleSet.getRules().size()).getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public byte[] serializeMappingSet(MappingSetAggregate mappingSet) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("mappingSetId", mappingSet.getId());
            return node.toString().getBytes(StandardCharsets.UTF_8);
        }
    }
}
