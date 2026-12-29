package vip.changpeng.myi18n.domain.release.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;

import java.util.ArrayList;
import java.util.List;

/**
 * 发布门禁与快照构建的输入：一次性汇总 catalog/policy 的待发布数据与发布参数。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseValidateCommandEntity {

    private String scope;
    private String defaultLocale;
    private Boolean materializeFallback;
    private Boolean requireReviewed;
    private Integer maxShardKeys;
    private Long maxShardBytes;

    @Builder.Default
    private List<KeyAggregate> keys = new ArrayList<>();
    private LocaleRegistryAggregate localeRegistry;
    @Builder.Default
    private List<NamespaceAggregate> namespaces = new ArrayList<>();
    private RuleSetAggregate ruleSet;
    @Builder.Default
    private List<MappingSetAggregate> mappingSets = new ArrayList<>();
    /** 术语库（发布前校验优选术语） */
    @Builder.Default
    private List<vip.changpeng.myi18n.domain.collab.model.entity.GlossaryTermEntity> glossary = new ArrayList<>();
}
