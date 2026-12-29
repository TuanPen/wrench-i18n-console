package vip.changpeng.myi18n.domain.catalog.adapter.repository;

import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;

import java.util.List;
import java.util.Optional;

public interface INamespaceRepository {

    List<NamespaceAggregate> listAll();

    Optional<NamespaceAggregate> findByName(String namespace);

    void save(NamespaceAggregate aggregate);
}
