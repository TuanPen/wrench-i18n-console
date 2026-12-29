package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseApprovalRepository;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseApprovalEntity;
import vip.changpeng.myi18n.infrastructure.dao.IReleaseApprovalDao;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleaseApprovalPO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ReleaseApprovalRepository implements IReleaseApprovalRepository {

    @Resource
    private IReleaseApprovalDao releaseApprovalDao;

    @Override
    public long insert(ReleaseApprovalEntity entity) {
        ReleaseApprovalPO po = toPO(entity);
        releaseApprovalDao.insert(po);
        return po.getId() == null ? 0L : po.getId();
    }

    @Override
    public Optional<ReleaseApprovalEntity> findById(long id) {
        return Optional.ofNullable(releaseApprovalDao.selectById(id)).map(this::toEntity);
    }

    @Override
    public List<ReleaseApprovalEntity> listByScope(String scope, int limit) {
        return releaseApprovalDao.selectByScope(scope, limit).stream().map(this::toEntity).toList();
    }

    @Override
    public List<ReleaseApprovalEntity> listDueScheduled(LocalDateTime now, int limit) {
        return releaseApprovalDao.selectDueScheduled(now, limit).stream().map(this::toEntity).toList();
    }

    @Override
    public void update(ReleaseApprovalEntity entity) {
        releaseApprovalDao.update(toPO(entity));
    }

    private ReleaseApprovalPO toPO(ReleaseApprovalEntity e) {
        return ReleaseApprovalPO.builder()
                .id(e.getId())
                .scope(e.getScope())
                .status(e.getStatus())
                .draftFingerprint(e.getDraftFingerprint())
                .note(e.getNote())
                .requestedBy(e.getRequestedBy())
                .requestedAt(e.getRequestedAt())
                .approvedBy(e.getApprovedBy())
                .approvedAt(e.getApprovedAt())
                .approvalNote(e.getApprovalNote())
                .publishAt(e.getPublishAt())
                .scheduleStatus(e.getScheduleStatus())
                .scheduleError(e.getScheduleError())
                .build();
    }

    private ReleaseApprovalEntity toEntity(ReleaseApprovalPO po) {
        return ReleaseApprovalEntity.builder()
                .id(po.getId())
                .scope(po.getScope())
                .status(po.getStatus())
                .draftFingerprint(po.getDraftFingerprint())
                .note(po.getNote())
                .requestedBy(po.getRequestedBy())
                .requestedAt(po.getRequestedAt())
                .approvedBy(po.getApprovedBy())
                .approvedAt(po.getApprovedAt())
                .approvalNote(po.getApprovalNote())
                .publishAt(po.getPublishAt())
                .scheduleStatus(po.getScheduleStatus())
                .scheduleError(po.getScheduleError())
                .build();
    }
}
