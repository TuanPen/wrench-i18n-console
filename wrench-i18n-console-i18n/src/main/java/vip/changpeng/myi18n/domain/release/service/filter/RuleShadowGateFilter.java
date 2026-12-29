package vip.changpeng.myi18n.domain.release.service.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.types.exception.AppException;

@Component
public class RuleShadowGateFilter implements IReleaseGateFilter {

    @Override
    public void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back) {
        RuleSetAggregate ruleSet = command.getRuleSet();
        if (ruleSet == null) {
            return;
        }
        try {
            ruleSet.normalizeAndValidate();
        } catch (AppException e) {
            back.addError("rule set: " + e.getMessage());
            return;
        }
        if (ruleSet.orderedEnabledRules().isEmpty()) {
            back.addWarning("no enabled rules in scope " + ruleSet.getScope());
        }
    }
}
