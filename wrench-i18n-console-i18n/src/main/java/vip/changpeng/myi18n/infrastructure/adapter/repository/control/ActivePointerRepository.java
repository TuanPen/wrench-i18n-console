package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IActivePointerRepository;
import vip.changpeng.myi18n.domain.release.model.aggregate.ActivePointerAggregate;
import vip.changpeng.myi18n.infrastructure.dao.IActivePointerDao;
import vip.changpeng.myi18n.infrastructure.dao.po.ActivePointerPO;

import java.util.Optional;

@Repository
public class ActivePointerRepository implements IActivePointerRepository {

    @Resource
    private IActivePointerDao activePointerDao;

    @Override
    public Optional<ActivePointerAggregate> find(String scope) {
        ActivePointerPO po = activePointerDao.selectByScope(scope);
        if (po == null) {
            return Optional.empty();
        }
        return Optional.of(ActivePointerAggregate.builder()
                .scope(po.getScope())
                .activeVersion(po.getActiveVersion() == null ? 0L : po.getActiveVersion())
                .previousVersion(po.getPreviousVersion())
                .emergencyDisabled(po.getEmergencyDisabled() != null && po.getEmergencyDisabled() == 1)
                .emergencyReason(po.getEmergencyReason())
                .emergencyUntil(po.getEmergencyUntil())
                .rowVersion(po.getRowVersion() == null ? 0 : po.getRowVersion())
                .updatedBy(po.getUpdatedBy())
                .updateTime(po.getUpdateTime())
                .build());
    }

    @Override
    public void createIfAbsent(String scope, String operator) {
        activePointerDao.insertIgnore(scope, operator == null ? "" : operator);
    }

    @Override
    public boolean compareAndSet(String scope, long expectedActiveVersion, long newActiveVersion, String operator) {
        return activePointerDao.casActive(scope, expectedActiveVersion, newActiveVersion, operator) > 0;
    }

    @Override
    public boolean setEmergency(String scope, boolean disabled, String reason, java.time.LocalDateTime until, String operator) {
        return activePointerDao.updateEmergency(scope, disabled ? 1 : 0, reason, until, operator) > 0;
    }
}
