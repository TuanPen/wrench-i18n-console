package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IAuditRepository;
import vip.changpeng.myi18n.domain.release.model.entity.AuditRecordEntity;
import vip.changpeng.myi18n.infrastructure.dao.IAuditDao;
import vip.changpeng.myi18n.infrastructure.dao.po.AuditLogPO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AuditRepository implements IAuditRepository {

    @Resource
    private IAuditDao auditDao;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    public void save(AuditRecordEntity record) {
        AuditLogPO po = AuditLogPO.builder()
                .targetType(record.getTargetType())
                .targetId(record.getTargetId() == null ? "" : record.getTargetId())
                .action(record.getAction())
                .beforeJson(jsonOrNull(record.getBeforeJson()))
                .afterJson(jsonOrNull(record.getAfterJson()))
                .operator(record.getOperator() == null ? "" : record.getOperator())
                .traceId(record.getTraceId() == null ? "" : record.getTraceId())
                .createTime(record.getCreateTime() == null ? LocalDateTime.now() : record.getCreateTime())
                .build();
        auditDao.insert(po);
        record.setId(po.getId());
    }

    @Override
    public List<AuditRecordEntity> listRecent(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        List<AuditRecordEntity> list = new ArrayList<>();
        for (AuditLogPO po : auditDao.selectRecent(safeLimit)) {
            list.add(AuditRecordEntity.builder()
                    .id(po.getId())
                    .targetType(po.getTargetType())
                    .targetId(po.getTargetId())
                    .action(po.getAction())
                    .beforeJson(po.getBeforeJson())
                    .afterJson(po.getAfterJson())
                    .operator(po.getOperator())
                    .traceId(po.getTraceId())
                    .createTime(po.getCreateTime())
                    .build());
        }
        return list;
    }

    private String jsonOrNull(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            objectMapper.readTree(raw);
            return raw;
        } catch (Exception e) {
            try {
                return objectMapper.writeValueAsString(raw);
            } catch (Exception ex) {
                return null;
            }
        }
    }
}
