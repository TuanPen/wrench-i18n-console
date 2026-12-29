package vip.changpeng.myi18n.domain.release.service.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.domain.shared.model.valobj.ShardBucketRule;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 分片容量：按 module 分桶后单桶不得超 maxShardKeys；桶数记入校验结果报告。
 */
@Component
public class ShardSizeGateFilter implements IReleaseGateFilter {

    @Override
    public void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back) {
        Set<String> nsSet = KeyReferenceGateFilter.enabledNamespaces(command);
        int maxKeys = command.getMaxShardKeys() == null || command.getMaxShardKeys() <= 0 ? 5000 : command.getMaxShardKeys();
        Map<String, List<String>> modulesByNs = new LinkedHashMap<>();
        for (String ns : nsSet) {
            modulesByNs.put(ns, new ArrayList<>());
        }
        if (command.getKeys() != null) {
            for (KeyAggregate key : command.getKeys()) {
                List<String> modules = modulesByNs.get(key.getNamespace());
                if (modules != null) {
                    modules.add(key.getModule());
                }
            }
        }
        for (Map.Entry<String, List<String>> e : modulesByNs.entrySet()) {
            try {
                int buckets = ShardBucketRule.chooseBucketCount(e.getValue(), maxKeys);
                back.getBucketCounts().put(e.getKey(), buckets);
            } catch (IllegalStateException ex) {
                back.addError("namespace " + e.getKey() + ": " + ex.getMessage());
            }
        }
    }
}
