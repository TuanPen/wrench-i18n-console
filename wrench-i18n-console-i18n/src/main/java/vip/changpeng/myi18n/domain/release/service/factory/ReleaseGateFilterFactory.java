package vip.changpeng.myi18n.domain.release.service.factory;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.release.service.filter.IReleaseGateFilter;
import vip.changpeng.myi18n.domain.release.service.filter.GlossaryConsistencyGateFilter;
import vip.changpeng.myi18n.domain.release.service.filter.KeyReferenceGateFilter;
import vip.changpeng.myi18n.domain.release.service.filter.LocaleFallbackGateFilter;
import vip.changpeng.myi18n.domain.release.service.filter.MappingConflictGateFilter;
import vip.changpeng.myi18n.domain.release.service.filter.RuleShadowGateFilter;
import vip.changpeng.myi18n.domain.release.service.filter.ShardSizeGateFilter;
import vip.changpeng.myi18n.domain.release.service.filter.TranslationCompletenessGateFilter;

import java.util.List;

/**
 * 发布门禁顺序：语言回退 → 引用完整性 → 映射冲突 → 规则遮蔽 → 译文完整性 → 分片容量。
 */
@Component
public class ReleaseGateFilterFactory {

    private final List<IReleaseGateFilter> filters;

    public ReleaseGateFilterFactory(LocaleFallbackGateFilter f1,
                                    KeyReferenceGateFilter f2,
                                    MappingConflictGateFilter f3,
                                    RuleShadowGateFilter f4,
                                    TranslationCompletenessGateFilter f5,
                                    ShardSizeGateFilter f6,
                                    GlossaryConsistencyGateFilter f7) {
        this.filters = List.of(f1, f2, f3, f4, f5, f6, f7);
    }

    public List<IReleaseGateFilter> chain() {
        return filters;
    }
}
