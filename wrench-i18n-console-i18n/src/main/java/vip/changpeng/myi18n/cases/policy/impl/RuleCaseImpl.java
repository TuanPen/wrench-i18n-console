package vip.changpeng.myi18n.cases.policy.impl;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.changpeng.myi18n.api.dto.admin.FieldFormatDTO;
import vip.changpeng.myi18n.api.dto.admin.FieldMappingDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleActionDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleConditionDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleSetResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleSetSaveRequestDTO;
import vip.changpeng.myi18n.cases.policy.IRuleCase;
import vip.changpeng.myi18n.domain.catalog.model.valobj.MissingPolicyEnumVO;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.RuleEntity;
import vip.changpeng.myi18n.domain.policy.model.valobj.FieldFormatVO;
import vip.changpeng.myi18n.domain.policy.model.valobj.FieldMappingVO;
import vip.changpeng.myi18n.domain.policy.model.valobj.RuleActionVO;
import vip.changpeng.myi18n.domain.policy.model.valobj.RuleConditionVO;
import vip.changpeng.myi18n.domain.policy.model.valobj.TransformModeEnumVO;
import vip.changpeng.myi18n.domain.policy.service.IRuleService;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class RuleCaseImpl implements IRuleCase {

    @Resource
    private IRuleService ruleService;

    @Override
    public RuleSetResponseDTO load(String scope) {
        return toResponse(ruleService.load(scope));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RuleSetResponseDTO save(RuleSetSaveRequestDTO request, String operator) {
        List<RuleEntity> rules = new ArrayList<>();
        if (request.getRules() != null) {
            for (RuleDTO dto : request.getRules()) {
                if (dto != null) {
                    rules.add(toEntity(dto));
                }
            }
        }
        return toResponse(ruleService.saveAll(request.getScope(), rules, operator));
    }

    private RuleEntity toEntity(RuleDTO dto) {
        return RuleEntity.builder()
                .id(dto.getId())
                .name(dto.getName())
                .enabled(dto.getEnabled())
                .remark(dto.getRemark())
                .condition(toCondition(dto.getCondition()))
                .action(toAction(dto.getAction()))
                .build();
    }

    private RuleConditionVO toCondition(RuleConditionDTO dto) {
        if (dto == null) {
            return new RuleConditionVO();
        }
        return RuleConditionVO.builder()
                .routePatterns(copy(dto.getRoutePatterns()))
                .statusCodes(copy(dto.getStatusCodes()))
                .contentTypes(copy(dto.getContentTypes()))
                .minBodyBytes(dto.getMinBodyBytes())
                .maxBodyBytes(dto.getMaxBodyBytes())
                .tenants(copy(dto.getTenants()))
                .channels(copy(dto.getChannels()))
                .grayPercent(dto.getGrayPercent())
                .markerRequired(dto.getMarkerRequired())
                .build();
    }

    private RuleActionVO toAction(RuleActionDTO dto) {
        if (dto == null) {
            return null;
        }
        List<FieldMappingVO> fieldMappings = new ArrayList<>();
        if (dto.getFieldMappings() != null) {
            for (FieldMappingDTO fm : dto.getFieldMappings()) {
                if (fm != null) {
                    fieldMappings.add(FieldMappingVO.builder()
                            .selector(fm.getSelector())
                            .mappingSetId(fm.getMappingSetId())
                            .build());
                }
            }
        }
        List<FieldFormatVO> fieldFormats = new ArrayList<>();
        if (dto.getFieldFormats() != null) {
            for (FieldFormatDTO ff : dto.getFieldFormats()) {
                if (ff != null) {
                    fieldFormats.add(FieldFormatVO.builder()
                            .selector(ff.getSelector())
                            .formatKey(ff.getFormatKey())
                            .timezone(ff.getTimezone())
                            .build());
                }
            }
        }
        return RuleActionVO.builder()
                .mode(parseMode(dto.getMode()))
                .namespaces(copy(dto.getNamespaces()))
                .mappingSetIds(copy(dto.getMappingSetIds()))
                .fieldMappings(fieldMappings)
                .fieldFormats(fieldFormats)
                .missingPolicy(parseMissingPolicy(dto.getMissingPolicy()))
                .build();
    }

    private RuleSetResponseDTO toResponse(RuleSetAggregate aggregate) {
        List<RuleResponseDTO> rules = new ArrayList<>();
        if (aggregate.getRules() != null) {
            for (RuleEntity rule : aggregate.getRules()) {
                rules.add(RuleResponseDTO.builder()
                        .id(rule.getId())
                        .scope(rule.getScope())
                        .priority(rule.getPriority())
                        .enabled(rule.getEnabled())
                        .name(rule.getName())
                        .condition(toConditionDTO(rule.getCondition()))
                        .action(toActionDTO(rule.getAction()))
                        .remark(rule.getRemark())
                        .updateTime(rule.getUpdateTime())
                        .build());
            }
        }
        return RuleSetResponseDTO.builder().scope(aggregate.getScope()).rules(rules).build();
    }

    private RuleConditionDTO toConditionDTO(RuleConditionVO c) {
        if (c == null) {
            return null;
        }
        return RuleConditionDTO.builder()
                .routePatterns(copy(c.getRoutePatterns()))
                .statusCodes(copy(c.getStatusCodes()))
                .contentTypes(copy(c.getContentTypes()))
                .minBodyBytes(c.getMinBodyBytes())
                .maxBodyBytes(c.getMaxBodyBytes())
                .tenants(copy(c.getTenants()))
                .channels(copy(c.getChannels()))
                .grayPercent(c.getGrayPercent())
                .markerRequired(c.getMarkerRequired())
                .build();
    }

    private RuleActionDTO toActionDTO(RuleActionVO a) {
        if (a == null) {
            return null;
        }
        List<FieldMappingDTO> fieldMappings = new ArrayList<>();
        if (a.getFieldMappings() != null) {
            for (FieldMappingVO fm : a.getFieldMappings()) {
                fieldMappings.add(FieldMappingDTO.builder().selector(fm.getSelector()).mappingSetId(fm.getMappingSetId()).build());
            }
        }
        List<FieldFormatDTO> fieldFormats = new ArrayList<>();
        if (a.getFieldFormats() != null) {
            for (FieldFormatVO ff : a.getFieldFormats()) {
                fieldFormats.add(FieldFormatDTO.builder().selector(ff.getSelector()).formatKey(ff.getFormatKey()).timezone(ff.getTimezone()).build());
            }
        }
        return RuleActionDTO.builder()
                .mode(a.getMode() == null ? null : a.getMode().name())
                .namespaces(copy(a.getNamespaces()))
                .mappingSetIds(copy(a.getMappingSetIds()))
                .fieldMappings(fieldMappings)
                .fieldFormats(fieldFormats)
                .missingPolicy(a.getMissingPolicy() == null ? null : a.getMissingPolicy().name())
                .build();
    }

    private static TransformModeEnumVO parseMode(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return TransformModeEnumVO.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "invalid transform mode: " + raw);
        }
    }

    private static MissingPolicyEnumVO parseMissingPolicy(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return MissingPolicyEnumVO.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "invalid missingPolicy: " + raw);
        }
    }

    private static <T> List<T> copy(List<T> source) {
        return source == null ? new ArrayList<>() : new ArrayList<>(source);
    }
}
