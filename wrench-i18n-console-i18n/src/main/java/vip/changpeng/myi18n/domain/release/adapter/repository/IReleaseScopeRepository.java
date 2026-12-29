package vip.changpeng.myi18n.domain.release.adapter.repository;

import vip.changpeng.myi18n.domain.release.model.entity.ReleaseScopeEntity;

import java.util.List;
import java.util.Optional;

/** 发布作用域仓储 */
public interface IReleaseScopeRepository {
    List<ReleaseScopeEntity> listAll();
    Optional<ReleaseScopeEntity> find(String scope);
    void upsert(ReleaseScopeEntity entity);
    void delete(String scope);
}
