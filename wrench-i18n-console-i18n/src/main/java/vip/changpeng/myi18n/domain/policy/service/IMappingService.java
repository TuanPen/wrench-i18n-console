package vip.changpeng.myi18n.domain.policy.service;

import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;

import java.util.List;

public interface IMappingService {

    List<MappingSetAggregate> list();

    MappingSetAggregate save(MappingSetAggregate aggregate, String operator);

    void delete(String id);
}
