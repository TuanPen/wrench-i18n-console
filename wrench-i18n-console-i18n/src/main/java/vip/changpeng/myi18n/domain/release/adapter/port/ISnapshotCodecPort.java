package vip.changpeng.myi18n.domain.release.adapter.port;

import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotManifestVO;

import java.util.Map;

/**
 * 快照结构序列化端口（JSON 编解码由基础设施实现，领域不依赖 JSON 库）。
 */
public interface ISnapshotCodecPort {

    byte[] serializeManifest(SnapshotManifestVO manifest);

    /** entries: key -> 已可解析的模板文本（PLAIN 已转义） */
    byte[] serializeShard(String namespace, String locale, int bucket, Map<String, String> entries);

    byte[] serializeRules(RuleSetAggregate ruleSet);

    byte[] serializeMappingSet(MappingSetAggregate mappingSet);
}
