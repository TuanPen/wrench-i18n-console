package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.collab.adapter.repository.IReviewTaskRepository;
import vip.changpeng.myi18n.domain.collab.model.entity.ReviewTaskEntity;
import vip.changpeng.myi18n.infrastructure.dao.IReviewTaskDao;
import vip.changpeng.myi18n.infrastructure.dao.po.ReviewTaskPO;

import java.util.List;
import java.util.Optional;

@Repository
public class ReviewTaskRepository implements IReviewTaskRepository {

    @Resource
    private IReviewTaskDao reviewTaskDao;

    @Override
    public List<ReviewTaskEntity> list(String status, String assignee, int limit) {
        return reviewTaskDao.selectList(status, assignee, limit).stream().map(this::toEntity).toList();
    }

    @Override
    public Optional<ReviewTaskEntity> findById(Long id) {
        return id == null ? Optional.empty()
                : Optional.ofNullable(reviewTaskDao.selectById(id)).map(this::toEntity);
    }

    @Override
    public long save(ReviewTaskEntity e) {
        ReviewTaskPO po = toPO(e);
        reviewTaskDao.insert(po);
        return po.getId();
    }

    @Override
    public void update(ReviewTaskEntity e) {
        reviewTaskDao.update(toPO(e));
    }

    private ReviewTaskPO toPO(ReviewTaskEntity e) {
        return ReviewTaskPO.builder()
                .id(e.getId()).title(e.getTitle()).namespace(e.getNamespace()).locale(e.getLocale())
                .assignee(e.getAssignee()).status(e.getStatus()).dueDate(e.getDueDate()).note(e.getNote())
                .keyIds(e.getKeyIds()).createdBy(e.getCreatedBy()).createTime(e.getCreateTime())
                .updatedBy(e.getUpdatedBy()).updateTime(e.getUpdateTime()).build();
    }

    private ReviewTaskEntity toEntity(ReviewTaskPO p) {
        return ReviewTaskEntity.builder()
                .id(p.getId()).title(p.getTitle()).namespace(p.getNamespace()).locale(p.getLocale())
                .assignee(p.getAssignee()).status(p.getStatus()).dueDate(p.getDueDate()).note(p.getNote())
                .keyIds(p.getKeyIds()).createdBy(p.getCreatedBy()).createTime(p.getCreateTime())
                .updatedBy(p.getUpdatedBy()).updateTime(p.getUpdateTime()).build();
    }
}
