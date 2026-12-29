package vip.changpeng.myi18n.domain.policy.service.rule;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.policy.adapter.repository.IRuleSetRepository;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.RuleEntity;
import vip.changpeng.myi18n.domain.policy.service.IRuleService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RuleServiceImpl implements IRuleService {

    @Resource
    private IRuleSetRepository ruleSetRepository;

    @Override
    public RuleSetAggregate load(String scope) {
        String s = scope == null || scope.isBlank() ? "default" : scope.trim();
        RuleSetAggregate aggregate = ruleSetRepository.loadByScope(s);
        if (aggregate == null) {
            return RuleSetAggregate.builder().scope(s).rules(new ArrayList<>()).rowVersion(0).build();
        }
        return aggregate;
    }

    @Override
    public RuleSetAggregate saveAll(String scope, List<RuleEntity> rules, String operator) {
        String s = scope == null || scope.isBlank() ? "default" : scope.trim();
        String op = operator == null || operator.isBlank() ? "admin" : operator.trim();
        LocalDateTime now = LocalDateTime.now();
        RuleSetAggregate aggregate = RuleSetAggregate.builder()
                .scope(s)
                .rules(rules == null ? new ArrayList<>() : new ArrayList<>(rules))
                .build();
        aggregate.normalizeAndValidate();
        for (RuleEntity rule : aggregate.getRules()) {
            rule.setUpdatedBy(op);
            rule.setUpdateTime(now);
        }
        ruleSetRepository.replace(aggregate);
        return load(s);
    }
}
