package vip.changpeng.myi18n.domain.policy.service;

import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.RuleEntity;

import java.util.List;

public interface IRuleService {

    RuleSetAggregate load(String scope);

    RuleSetAggregate saveAll(String scope, List<RuleEntity> rules, String operator);
}
