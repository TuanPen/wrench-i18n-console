package vip.changpeng.myi18n.domain.policy.adapter.repository;

import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;

import java.util.List;
import java.util.Optional;

public interface IMappingSetRepository {

    List<MappingSetAggregate> listAll();

    Optional<MappingSetAggregate> findById(String id);

    void save(MappingSetAggregate aggregate);

    void delete(String id);
}
