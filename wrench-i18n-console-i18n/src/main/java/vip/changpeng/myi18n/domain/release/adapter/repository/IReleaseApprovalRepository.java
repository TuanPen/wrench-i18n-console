package vip.changpeng.myi18n.domain.release.adapter.repository;

import vip.changpeng.myi18n.domain.release.model.entity.ReleaseApprovalEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** 发布审批记录仓储 */
public interface IReleaseApprovalRepository {

    long insert(ReleaseApprovalEntity entity);

    Optional<ReleaseApprovalEntity> findById(long id);

    List<ReleaseApprovalEntity> listByScope(String scope, int limit);

    /** 查询到期待执行的定时发布（APPROVED + SCHEDULED 且 publish_at <= now） */
    List<ReleaseApprovalEntity> listDueScheduled(LocalDateTime now, int limit);

    void update(ReleaseApprovalEntity entity);
}
