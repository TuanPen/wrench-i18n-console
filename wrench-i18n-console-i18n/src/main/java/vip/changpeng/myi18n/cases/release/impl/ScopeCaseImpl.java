package vip.changpeng.myi18n.cases.release.impl;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.api.dto.admin.ReleaseScopeDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseScopeSaveRequestDTO;
import vip.changpeng.myi18n.cases.release.IScopeCase;
import vip.changpeng.myi18n.domain.release.adapter.repository.IActivePointerRepository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseScopeRepository;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseScopeEntity;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ScopeCaseImpl implements IScopeCase {

    private static final Pattern SCOPE_PATTERN = Pattern.compile("[a-z][a-z0-9_-]{0,63}");
    private static final String DEFAULT_SCOPE = "default";

    @Resource
    private IReleaseScopeRepository scopeRepository;
    @Resource
    private IActivePointerRepository activePointerRepository;

    @Override
    public List<ReleaseScopeDTO> list() {
        return scopeRepository.listAll().stream().map(this::toDTO).toList();
    }

    @Override
    public ReleaseScopeDTO save(ReleaseScopeSaveRequestDTO request, String operator) {
        if (request == null || request.getScope() == null || !SCOPE_PATTERN.matcher(request.getScope().trim()).matches()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER,
                    "scope 必填且需匹配 [a-z][a-z0-9_-]{0,63}");
        }
        String scope = request.getScope().trim();
        String op = operator == null || operator.isBlank() ? "admin" : operator.trim();
        LocalDateTime now = LocalDateTime.now();
        boolean creating = scopeRepository.find(scope).isEmpty();
        if (DEFAULT_SCOPE.equals(scope) && Boolean.FALSE.equals(request.getEnabled())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "default 作用域不能停用");
        }
        ReleaseScopeEntity entity = ReleaseScopeEntity.builder()
                .scope(scope)
                .name(request.getName() == null || request.getName().isBlank() ? scope : request.getName().trim())
                .description(request.getDescription() == null ? "" : request.getDescription())
                .defaultLocale(request.getDefaultLocale() == null || request.getDefaultLocale().isBlank()
                        ? "zh-CN" : request.getDefaultLocale().trim())
                .enabled(request.getEnabled() == null || request.getEnabled())
                .createdBy(op)
                .createTime(now)
                .updatedBy(op)
                .updateTime(now)
                .build();
        scopeRepository.upsert(entity);
        if (creating) {
            activePointerRepository.createIfAbsent(scope, op);
        }
        return toDTO(entity);
    }

    @Override
    public void delete(String scope, String operator) {
        if (scope == null || scope.isBlank()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "scope is required");
        }
        String target = scope.trim();
        if (DEFAULT_SCOPE.equals(target)) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "default 作用域不能删除");
        }
        scopeRepository.delete(target);
    }

    private ReleaseScopeDTO toDTO(ReleaseScopeEntity e) {
        return ReleaseScopeDTO.builder()
                .scope(e.getScope()).name(e.getName()).description(e.getDescription())
                .defaultLocale(e.getDefaultLocale()).enabled(e.getEnabled())
                .createdBy(e.getCreatedBy()).createTime(e.getCreateTime())
                .updatedBy(e.getUpdatedBy()).updateTime(e.getUpdateTime()).build();
    }
}
