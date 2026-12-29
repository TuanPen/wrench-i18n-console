package vip.changpeng.myi18n.domain.release.service.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.RuleEntity;
import vip.changpeng.myi18n.domain.policy.model.valobj.RuleActionVO;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 引用完整性：规则引用的命名空间/映射集必须存在；词条落在已注册启用的命名空间里。
 */
@Component
public class KeyReferenceGateFilter implements IReleaseGateFilter {

    @Override
    public void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back) {
        Set<String> nsSet = enabledNamespaces(command);
        if (nsSet.isEmpty()) {
            back.addError("no enabled namespace");
        }
        Set<String> mappingIds = new HashSet<>();
        if (command.getMappingSets() != null) {
            for (MappingSetAggregate set : command.getMappingSets()) {
                if (set != null && set.getId() != null) {
                    mappingIds.add(set.getId());
                }
            }
        }
        Set<String> unregistered = new LinkedHashSet<>();
        if (command.getKeys() != null) {
            for (KeyAggregate key : command.getKeys()) {
                if (!nsSet.contains(key.getNamespace())) {
                    unregistered.add(key.getNamespace());
                }
            }
        }
        if (!unregistered.isEmpty()) {
            back.addWarning("keys exist in unregistered/disabled namespace: " + unregistered);
        }
        RuleSetAggregate ruleSet = command.getRuleSet();
        if (ruleSet == null || ruleSet.getRules() == null) {
            return;
        }
        for (RuleEntity rule : ruleSet.getRules()) {
            if (rule == null || !Boolean.TRUE.equals(rule.getEnabled()) || rule.getAction() == null) {
                continue;
            }
            RuleActionVO action = rule.getAction();
            String ruleName = rule.getName() == null ? "rule" : rule.getName();
            if (action.getNamespaces() != null) {
                for (String ns : action.getNamespaces()) {
                    if (!nsSet.contains(ns)) {
                        back.addError("rule '" + ruleName + "' references unknown namespace: " + ns);
                    }
                }
            }
            if (action.getMappingSetIds() != null) {
                for (String id : action.getMappingSetIds()) {
                    if (!mappingIds.contains(id)) {
                        back.addError("rule '" + ruleName + "' references unknown mapping set: " + id);
                    }
                }
            }
            if (action.getFieldMappings() != null) {
                for (var fm : action.getFieldMappings()) {
                    if (fm != null && fm.getMappingSetId() != null && !mappingIds.contains(fm.getMappingSetId())) {
                        back.addError("rule '" + ruleName + "' field mapping references unknown mapping set: "
                                + fm.getMappingSetId());
                    }
                }
            }
        }
    }

    static Set<String> enabledNamespaces(ReleaseValidateCommandEntity command) {
        Set<String> nsSet = new LinkedHashSet<>();
        if (command.getNamespaces() != null) {
            for (NamespaceAggregate ns : command.getNamespaces()) {
                if (ns != null && ns.getNamespace() != null && !Boolean.FALSE.equals(ns.getEnabled())) {
                    nsSet.add(ns.getNamespace());
                }
            }
        }
        return nsSet;
    }
}
