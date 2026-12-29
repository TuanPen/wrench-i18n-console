package vip.changpeng.myi18n.cases.policy.impl;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.changpeng.myi18n.api.dto.admin.MappingEntryDTO;
import vip.changpeng.myi18n.api.dto.admin.MappingSetResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.MappingSetSaveRequestDTO;
import vip.changpeng.myi18n.cases.policy.IMappingCase;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.entity.MappingEntryEntity;
import vip.changpeng.myi18n.domain.policy.service.IMappingService;

import java.util.ArrayList;
import java.util.List;

@Service
public class MappingCaseImpl implements IMappingCase {

    @Resource
    private IMappingService mappingService;

    @Override
    public List<MappingSetResponseDTO> list() {
        return mappingService.list().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MappingSetResponseDTO save(MappingSetSaveRequestDTO request, String operator) {
        List<MappingEntryEntity> entries = new ArrayList<>();
        if (request.getEntries() != null) {
            for (MappingEntryDTO dto : request.getEntries()) {
                if (dto != null) {
                    entries.add(MappingEntryEntity.builder()
                            .sourceValue(dto.getSourceValue())
                            .locale(dto.getLocale())
                            .targetValue(dto.getTargetValue())
                            .build());
                }
            }
        }
        MappingSetAggregate aggregate = MappingSetAggregate.builder()
                .id(request.getId())
                .namespace(request.getNamespace())
                .matchWholeValue(request.getMatchWholeValue())
                .enabled(request.getEnabled())
                .description(request.getDescription())
                .entries(entries)
                .build();
        return toResponse(mappingService.save(aggregate, operator));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String id) {
        mappingService.delete(id);
    }

    private MappingSetResponseDTO toResponse(MappingSetAggregate aggregate) {
        List<MappingEntryDTO> entries = new ArrayList<>();
        if (aggregate.getEntries() != null) {
            for (MappingEntryEntity e : aggregate.getEntries()) {
                entries.add(MappingEntryDTO.builder()
                        .sourceValue(e.getSourceValue())
                        .locale(e.getLocale())
                        .targetValue(e.getTargetValue())
                        .build());
            }
        }
        return MappingSetResponseDTO.builder()
                .id(aggregate.getId())
                .namespace(aggregate.getNamespace())
                .matchWholeValue(aggregate.getMatchWholeValue())
                .enabled(aggregate.getEnabled())
                .description(aggregate.getDescription())
                .updatedBy(aggregate.getUpdatedBy())
                .updateTime(aggregate.getUpdateTime())
                .entries(entries)
                .build();
    }
}
