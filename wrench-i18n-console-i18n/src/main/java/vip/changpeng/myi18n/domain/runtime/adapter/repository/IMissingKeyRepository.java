package vip.changpeng.myi18n.domain.runtime.adapter.repository;

import vip.changpeng.myi18n.domain.runtime.model.entity.MissingKeyStatEntity;

import java.util.List;

/** 缺失词条统计仓储 */
public interface IMissingKeyRepository {

    void batchAccumulate(List<MissingKeyStatEntity> items);

    List<MissingKeyStatEntity> listTop(String namespace, int limit);
}
