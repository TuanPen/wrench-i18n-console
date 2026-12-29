package vip.changpeng.myi18n.domain.catalog.service;

import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;

import java.util.List;

public interface IKeyService {

    List<KeyAggregate> list(String namespace);

    KeyAggregate get(Long id);

    KeyAggregate getByFullKey(String fullKey);

    KeyAggregate save(KeyValidateCommandEntity command);

    KeyAggregate upsertTranslation(Long keyId, TranslationEntity translation, String operator);

    KeyAggregate review(Long keyId, String locale, String operator);

    KeyAggregate deprecate(Long keyId, String operator);
}
