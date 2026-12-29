package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.policy.adapter.repository.IRuleSetRepository;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.RuleEntity;
import vip.changpeng.myi18n.domain.policy.model.valobj.RuleActionVO;
import vip.changpeng.myi18n.domain.policy.model.valobj.RuleConditionVO;
import vip.changpeng.myi18n.infrastructure.dao.IRuleDao;
import vip.changpeng.myi18n.infrastructure.dao.po.RulePO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RuleSetRepository implements IRuleSetRepository {

    @Resource
    private IRuleDao ruleDao;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    public RuleSetAggregate loadByScope(String scope) {
        List<RuleEntity> rules = new ArrayList<>();
        for (RulePO po : ruleDao.selectByScope(scope)) {
            rules.add(RuleEntity.builder()
                    .id(po.getId())
                    .scope(po.getScope())
                    .priority(po.getPriority())
                    .enabled(po.getEnabled() != null && po.getEnabled() == 1)
                    .name(po.getName())
                    .condition(read(po.getConditionJson(), RuleConditionVO.class))
                    .action(read(po.getActionJson(), RuleActionVO.class))
                    .remark(po.getRemark() == null ? "" : po.getRemark())
                    .rowVersion(po.getRowVersion() == null ? 0 : po.getRowVersion())
                    .updatedBy(po.getUpdatedBy())
                    .updateTime(po.getUpdateTime())
                    .build());
        }
        return RuleSetAggregate.builder().scope(scope).rules(rules).rowVersion(0).build();
    }

    @Override
    public void replace(RuleSetAggregate aggregate) {
        ruleDao.deleteByScope(aggregate.getScope());
        if (aggregate.getRules() == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (RuleEntity rule : aggregate.getRules()) {
            RulePO po = RulePO.builder()
                    .scope(aggregate.getScope())
                    .priority(rule.getPriority())
                    .enabled(Boolean.TRUE.equals(rule.getEnabled()) ? 1 : 0)
                    .name(rule.getName())
                    .conditionJson(write(rule.getCondition()))
                    .actionJson(write(rule.getAction()))
                    .remark(rule.getRemark() == null ? "" : rule.getRemark())
                    .rowVersion(0)
                    .updatedBy(rule.getUpdatedBy() == null ? "" : rule.getUpdatedBy())
                    .createTime(now)
                    .updateTime(now)
                    .build();
            ruleDao.insert(po);
            rule.setId(po.getId());
        }
    }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "rule serialize error: " + e.getMessage());
        }
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "invalid rule data in db: " + e.getMessage());
        }
    }
}
