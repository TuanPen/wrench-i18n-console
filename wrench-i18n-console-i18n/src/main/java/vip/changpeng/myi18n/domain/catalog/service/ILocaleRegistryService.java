package vip.changpeng.myi18n.domain.catalog.service;

import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;

import java.util.List;

public interface ILocaleRegistryService {

    List<LocaleEntity> list();

    LocaleRegistryAggregate loadRegistry();

    LocaleEntity save(LocaleEntity entity, String operator);
}
