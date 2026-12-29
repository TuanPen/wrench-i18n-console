package vip.changpeng.myi18n.domain.collab.adapter.repository;

import vip.changpeng.myi18n.domain.collab.model.entity.ReviewTaskEntity;

import java.util.List;
import java.util.Optional;

/** 审校任务仓储 */
public interface IReviewTaskRepository {
    List<ReviewTaskEntity> list(String status, String assignee, int limit);
    Optional<ReviewTaskEntity> findById(Long id);
    long save(ReviewTaskEntity entity);
    void update(ReviewTaskEntity entity);
}
