package vip.changpeng.myi18n.cases.catalog.impl;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.changpeng.myi18n.api.dto.admin.NamespaceResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.NamespaceSaveRequestDTO;
import vip.changpeng.myi18n.cases.catalog.INamespaceCase;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.catalog.model.valobj.MissingPolicyEnumVO;
import vip.changpeng.myi18n.domain.catalog.service.INamespaceService;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.util.List;
import java.util.Locale;

@Service
public class NamespaceCaseImpl implements INamespaceCase {

    @Resource
    private INamespaceService namespaceService;

    @Override
    public List<NamespaceResponseDTO> list() {
        return namespaceService.list().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NamespaceResponseDTO create(NamespaceSaveRequestDTO request) {
        return toResponse(namespaceService.create(toAggregate(request)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NamespaceResponseDTO save(NamespaceSaveRequestDTO request) {
        return toResponse(namespaceService.save(toAggregate(request)));
    }

    private NamespaceAggregate toAggregate(NamespaceSaveRequestDTO request) {
        return NamespaceAggregate.builder()
                .namespace(request.getNamespace())
                .appChannel(request.getAppChannel())
                .missingPolicy(parseMissingPolicy(request.getMissingPolicy()))
                .embeddedMarkerEnabled(request.getEmbeddedMarkerEnabled())
                .description(request.getDescription())
                .enabled(request.getEnabled())
                .build();
    }

    private NamespaceResponseDTO toResponse(NamespaceAggregate a) {
        return NamespaceResponseDTO.builder()
                .namespace(a.getNamespace())
                .appChannel(a.getAppChannel())
                .missingPolicy(a.getMissingPolicy() == null ? null : a.getMissingPolicy().name())
                .embeddedMarkerEnabled(a.getEmbeddedMarkerEnabled())
                .description(a.getDescription())
                .enabled(a.getEnabled())
                .createTime(a.getCreateTime())
                .updateTime(a.getUpdateTime())
                .build();
    }

    private static MissingPolicyEnumVO parseMissingPolicy(String raw) {
        if (raw == null || raw.isBlank()) {
            return MissingPolicyEnumVO.DEFAULT_LOCALE;
        }
        try {
            return MissingPolicyEnumVO.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "invalid missingPolicy: " + raw);
        }
    }
}
