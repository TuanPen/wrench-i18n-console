package vip.changpeng.myi18n.cases.catalog.impl;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.changpeng.myi18n.api.dto.admin.LocaleResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.LocaleSaveRequestDTO;
import vip.changpeng.myi18n.cases.catalog.ILocaleRegistryCase;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.DirectionEnumVO;
import vip.changpeng.myi18n.domain.catalog.service.ILocaleRegistryService;

import java.util.List;

@Service
public class LocaleRegistryCaseImpl implements ILocaleRegistryCase {

    @Resource
    private ILocaleRegistryService localeRegistryService;

    @Override
    public List<LocaleResponseDTO> list() {
        return localeRegistryService.list().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LocaleResponseDTO save(LocaleSaveRequestDTO request, String operator) {
        LocaleEntity entity = LocaleEntity.builder()
                .localeTag(request.getLocaleTag())
                .aliasCodes(request.getAliasCodes())
                .fallback(request.getFallback())
                .direction(DirectionEnumVO.fromCode(request.getDirection()))
                .enabled(request.getEnabled() == null || request.getEnabled())
                .displayName(request.getDisplayName())
                .remark(request.getRemark())
                .sort(request.getSort())
                .build();
        return toResponse(localeRegistryService.save(entity, operator));
    }

    private LocaleResponseDTO toResponse(LocaleEntity e) {
        return LocaleResponseDTO.builder()
                .localeTag(e.getLocaleTag())
                .aliasCodes(e.getAliasCodes())
                .fallback(e.getFallback())
                .direction(e.getDirection() == null ? null : e.getDirection().code())
                .enabled(e.getEnabled())
                .displayName(e.getDisplayName())
                .remark(e.getRemark())
                .sort(e.getSort())
                .createTime(e.getCreateTime())
                .updateTime(e.getUpdateTime())
                .build();
    }
}
