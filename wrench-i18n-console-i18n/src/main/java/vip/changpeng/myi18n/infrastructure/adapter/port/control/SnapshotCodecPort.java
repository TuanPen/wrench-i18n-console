package vip.changpeng.myi18n.infrastructure.adapter.port.control;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.MappingEntryEntity;
import vip.changpeng.myi18n.domain.policy.model.entity.RuleEntity;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotCodecPort;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotManifestVO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 快照 JSON 编解码（纯本地库，不访问外部资源）。
 */
@Component
public class SnapshotCodecPort implements ISnapshotCodecPort {

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public byte[] serializeManifest(SnapshotManifestVO manifest) {
        return write(manifest);
    }

    @Override
    public byte[] serializeShard(String namespace, String locale, int bucket, Map<String, String> entries) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("namespace", namespace);
        node.put("locale", locale);
        node.put("bucket", bucket);
        node.put("entries", new TreeMap<>(entries));
        return write(node);
    }

    @Override
    public byte[] serializeRules(RuleSetAggregate ruleSet) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("scope", ruleSet.getScope());
        List<Map<String, Object>> rules = new ArrayList<>();
        if (ruleSet.getRules() != null) {
            for (RuleEntity rule : ruleSet.getRules()) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("id", rule.getId());
                r.put("priority", rule.getPriority());
                r.put("enabled", Boolean.TRUE.equals(rule.getEnabled()));
                r.put("name", rule.getName());
                r.put("condition", rule.getCondition());
                r.put("action", rule.getAction());
                r.put("remark", rule.getRemark());
                rules.add(r);
            }
        }
        node.put("rules", rules);
        return write(node);
    }

    @Override
    public byte[] serializeMappingSet(MappingSetAggregate mappingSet) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("mappingSetId", mappingSet.getId());
        node.put("namespace", mappingSet.getNamespace());
        node.put("matchWholeValue", Boolean.TRUE.equals(mappingSet.getMatchWholeValue()));
        Map<String, Map<String, String>> entries = new TreeMap<>();
        if (mappingSet.getEntries() != null) {
            for (MappingEntryEntity entry : mappingSet.getEntries()) {
                entries.computeIfAbsent(entry.getLocale(), k -> new TreeMap<>())
                        .put(entry.getSourceValue(), entry.getTargetValue());
            }
        }
        node.put("entries", entries);
        return write(node);
    }

    private byte[] write(Object value) {
        try {
            return objectMapper.writeValueAsBytes(value);
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "snapshot serialize error: " + e.getMessage());
        }
    }
}
