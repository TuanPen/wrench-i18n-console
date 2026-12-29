package vip.changpeng.myi18n.cases.release.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.domain.release.adapter.repository.IAuditRepository;
import vip.changpeng.myi18n.domain.release.model.entity.AuditRecordEntity;

import java.time.LocalDateTime;

@Service
public class ControlAuditCaseImpl implements IControlAuditCase {

    private static final String DEFAULT_OPERATOR = "admin";

    @Resource
    private IAuditRepository auditRepository;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    public void record(String targetType, String targetId, String action, Object before, Object after, String operator) {
        auditRepository.save(AuditRecordEntity.builder()
                .targetType(targetType)
                .targetId(targetId)
                .action(action)
                .beforeJson(toJson(before))
                .afterJson(toJson(after))
                .operator(operator == null || operator.isBlank() ? DEFAULT_OPERATOR : operator.trim())
                .createTime(LocalDateTime.now())
                .build());
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String text) {
            return text;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return String.valueOf(value);
        }
    }
}
