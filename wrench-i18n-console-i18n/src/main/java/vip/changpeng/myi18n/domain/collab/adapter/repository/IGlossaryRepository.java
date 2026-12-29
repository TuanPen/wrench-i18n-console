package vip.changpeng.myi18n.domain.collab.adapter.repository;

import vip.changpeng.myi18n.domain.collab.model.entity.GlossaryTermEntity;

import java.util.List;
import java.util.Optional;

/** 术语库仓储 */
public interface IGlossaryRepository {
    List<GlossaryTermEntity> list(String namespace, String locale);
    Optional<GlossaryTermEntity> findById(Long id);
    long save(GlossaryTermEntity entity);
    void delete(Long id);
}
