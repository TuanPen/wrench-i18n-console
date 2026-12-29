package vip.changpeng.myi18n.domain.catalog.adapter.repository;

import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;

import java.util.List;
import java.util.Optional;

public interface IKeyRepository {

    Optional<KeyAggregate> findById(Long id);

    Optional<KeyAggregate> findByFullKey(String fullKey);

    boolean existsByFullKey(String fullKey);

    List<KeyAggregate> listByNamespace(String namespace);

    List<KeyAggregate> listForSnapshot();

    Long save(KeyAggregate aggregate);
}
