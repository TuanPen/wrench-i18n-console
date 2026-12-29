package vip.changpeng.myi18n.domain.policy.adapter.repository;

import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;

public interface IRuleSetRepository {

    RuleSetAggregate loadByScope(String scope);

    void replace(RuleSetAggregate aggregate);
}
