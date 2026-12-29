package vip.changpeng.myi18n.domain.catalog.adapter.repository;

import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;

public interface ILocaleRegistryRepository {

    LocaleRegistryAggregate load();

    void save(LocaleRegistryAggregate aggregate);
}
