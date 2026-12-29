package vip.changpeng.myi18n.domain.release.adapter.repository;

import vip.changpeng.myi18n.domain.release.model.entity.AuditRecordEntity;

import java.util.List;

public interface IAuditRepository {

    void save(AuditRecordEntity record);

    List<AuditRecordEntity> listRecent(int limit);
}
