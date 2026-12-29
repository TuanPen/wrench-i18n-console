package vip.changpeng.myi18n.domain.catalog.service;

import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;

import java.util.List;

public interface INamespaceService {

    List<NamespaceAggregate> list();

    NamespaceAggregate create(NamespaceAggregate aggregate);

    NamespaceAggregate save(NamespaceAggregate aggregate);
}
