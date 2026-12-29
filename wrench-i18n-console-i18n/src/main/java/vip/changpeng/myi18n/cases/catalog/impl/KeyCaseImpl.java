package vip.changpeng.myi18n.cases.catalog.impl;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.changpeng.myi18n.api.dto.admin.KeyBatchResultDTO;
import vip.changpeng.myi18n.api.dto.admin.KeyImportResultDTO;
import vip.changpeng.myi18n.api.dto.admin.KeyResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.KeySaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationUpsertRequestDTO;
import vip.changpeng.myi18n.cases.catalog.IKeyCase;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationSourceEnumVO;
import vip.changpeng.myi18n.domain.catalog.service.IKeyService;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class KeyCaseImpl implements IKeyCase {

    @Resource
    private IKeyService keyService;

    @Override
    public List<KeyResponseDTO> list(String namespace) {
        return keyService.list(namespace).stream().map(this::toResponse).toList();
    }

    @Override
    public KeyResponseDTO get(Long id) {
        return toResponse(keyService.get(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KeyResponseDTO save(KeySaveRequestDTO request, String operator) {
        List<TranslationEntity> translations = null;
        if (request.getTranslations() != null) {
            translations = new ArrayList<>();
            for (TranslationDTO dto : request.getTranslations()) {
                translations.add(toTranslation(dto));
            }
        }
        KeyValidateCommandEntity command = KeyValidateCommandEntity.builder()
                .id(request.getId())
                .namespace(request.getNamespace())
                .module(request.getModule())
                .name(request.getName())
                .keyType(request.getKeyType())
                .description(request.getDescription())
                .context(request.getContext())
                .maxLength(request.getMaxLength())
                .translations(translations)
                .operator(operator)
                .build();
        return toResponse(keyService.save(command));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KeyResponseDTO upsertTranslation(Long keyId, String locale, TranslationUpsertRequestDTO request, String operator) {
        TranslationEntity translation = TranslationEntity.builder()
                .locale(locale)
                .value(request.getValue())
                .format(parseFormat(request.getFormat()))
                .source(parseSource(request.getSource()))
                .build();
        return toResponse(keyService.upsertTranslation(keyId, translation, operator));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KeyResponseDTO review(Long keyId, String locale, String operator) {
        return toResponse(keyService.review(keyId, locale, operator));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KeyResponseDTO deprecate(Long keyId, String operator) {
        return toResponse(keyService.deprecate(keyId, operator));
    }

    @Override
    public KeyImportResultDTO importKeys(List<KeySaveRequestDTO> keys, boolean overwrite, String operator) {
        if (keys == null || keys.isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "import list is empty");
        }
        java.util.Map<String, Long> existingIds = new java.util.HashMap<>();
        for (KeyAggregate a : keyService.list(null)) {
            existingIds.put(a.getFullKey(), a.getId());
        }
        int created = 0;
        int updated = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            KeySaveRequestDTO item = keys.get(i);
            String label = item == null ? ("row " + (i + 1))
                    : (item.getNamespace() + "." + item.getModule() + "." + item.getName());
            if (item == null || isBlank(item.getNamespace()) || isBlank(item.getModule()) || isBlank(item.getName())) {
                errors.add(label + ": namespace/module/name 不能为空");
                continue;
            }
            Long existingId = existingIds.get(label);
            if (existingId != null && !overwrite) {
                skipped++;
                continue;
            }
            try {
                if (existingId != null) {
                    item.setId(existingId);
                    keyService.save(toCommand(item, operator));
                    updated++;
                } else {
                    item.setId(null);
                    KeyAggregate saved = keyService.save(toCommand(item, operator));
                    existingIds.put(saved.getFullKey(), saved.getId());
                    created++;
                }
            } catch (RuntimeException e) {
                errors.add(label + ": " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
            }
        }
        return KeyImportResultDTO.builder()
                .total(keys.size())
                .created(created)
                .updated(updated)
                .skipped(skipped)
                .failed(errors.size())
                .errors(errors)
                .build();
    }

    @Override
    public KeyBatchResultDTO batchReview(List<Long> ids, String locale, String operator) {
        requireIdsAndLocale(ids, locale);
        int success = 0;
        List<String> errors = new ArrayList<>();
        for (Long id : ids) {
            try {
                keyService.review(id, locale, operator);
                success++;
            } catch (RuntimeException e) {
                errors.add(id + ": " + messageOf(e));
            }
        }
        return batchResult(ids, success, errors);
    }

    @Override
    public KeyBatchResultDTO batchDeprecate(List<Long> ids, String operator) {
        requireIds(ids);
        int success = 0;
        List<String> errors = new ArrayList<>();
        for (Long id : ids) {
            try {
                keyService.deprecate(id, operator);
                success++;
            } catch (RuntimeException e) {
                errors.add(id + ": " + messageOf(e));
            }
        }
        return batchResult(ids, success, errors);
    }

    @Override
    public KeyBatchResultDTO copyTranslations(List<Long> ids, String fromLocale, String toLocale, String operator) {
        requireIdsAndLocale(ids, fromLocale);
        requireIdsAndLocale(ids, toLocale);
        if (fromLocale.trim().equalsIgnoreCase(toLocale.trim())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "fromLocale and toLocale must be different");
        }
        int success = 0;
        List<String> errors = new ArrayList<>();
        for (Long id : ids) {
            try {
                KeyAggregate aggregate = keyService.get(id);
                TranslationEntity source = aggregate.translationOf(fromLocale.trim())
                        .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND,
                                "translation not found for locale " + fromLocale));
                TranslationEntity target = TranslationEntity.builder()
                        .locale(toLocale.trim())
                        .value(source.getValue())
                        .format(source.getFormat())
                        .source(TranslationSourceEnumVO.IMPORT)
                        .build();
                keyService.upsertTranslation(id, target, operator);
                success++;
            } catch (RuntimeException e) {
                errors.add(id + ": " + messageOf(e));
            }
        }
        return batchResult(ids, success, errors);
    }

    private KeyValidateCommandEntity toCommand(KeySaveRequestDTO request, String operator) {
        List<TranslationEntity> translations = null;
        if (request.getTranslations() != null) {
            translations = new ArrayList<>();
            for (TranslationDTO dto : request.getTranslations()) {
                if (dto != null && !isBlank(dto.getLocale()) && dto.getValue() != null) {
                    translations.add(toTranslation(dto));
                }
            }
        }
        return KeyValidateCommandEntity.builder()
                .id(request.getId())
                .namespace(request.getNamespace())
                .module(request.getModule())
                .name(request.getName())
                .keyType(request.getKeyType())
                .description(request.getDescription())
                .context(request.getContext())
                .maxLength(request.getMaxLength())
                .translations(translations)
                .operator(operator)
                .build();
    }

    private static void requireIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "ids is required");
        }
    }

    private static void requireIdsAndLocale(List<Long> ids, String locale) {
        requireIds(ids);
        if (isBlank(locale)) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "locale is required");
        }
    }

    private static KeyBatchResultDTO batchResult(List<Long> ids, int success, List<String> errors) {
        return KeyBatchResultDTO.builder()
                .total(ids.size())
                .success(success)
                .failed(errors.size())
                .errors(errors)
                .build();
    }

    private static String messageOf(RuntimeException e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private TranslationEntity toTranslation(TranslationDTO dto) {
        return TranslationEntity.builder()
                .locale(dto.getLocale())
                .value(dto.getValue())
                .format(parseFormat(dto.getFormat()))
                .source(parseSource(dto.getSource()))
                .build();
    }

    private KeyResponseDTO toResponse(KeyAggregate aggregate) {
        List<TranslationResponseDTO> translations = new ArrayList<>();
        if (aggregate.getTranslations() != null) {
            for (TranslationEntity t : aggregate.getTranslations()) {
                translations.add(TranslationResponseDTO.builder()
                        .locale(t.getLocale())
                        .value(t.getValue())
                        .format(t.getFormat() == null ? null : t.getFormat().name())
                        .status(t.getStatus() == null ? null : t.getStatus().name())
                        .source(t.getSource() == null ? null : t.getSource().name())
                        .updatedBy(t.getUpdatedBy())
                        .updateTime(t.getUpdateTime())
                        .build());
            }
        }
        return KeyResponseDTO.builder()
                .id(aggregate.getId())
                .namespace(aggregate.getNamespace())
                .module(aggregate.getModule())
                .name(aggregate.getName())
                .fullKey(aggregate.getFullKey())
                .keyType(aggregate.getKeyType() == null ? null : aggregate.getKeyType().name())
                .description(aggregate.getDescription())
                .context(aggregate.getContext())
                .placeholderSig(aggregate.getPlaceholderSig())
                .maxLength(aggregate.getMaxLength())
                .lifecycle(aggregate.getLifecycle() == null ? null : aggregate.getLifecycle().name())
                .rowVersion(aggregate.getRowVersion())
                .createdBy(aggregate.getCreatedBy())
                .createTime(aggregate.getCreateTime())
                .updatedBy(aggregate.getUpdatedBy())
                .updateTime(aggregate.getUpdateTime())
                .translations(translations)
                .build();
    }

    private static TranslationFormatEnumVO parseFormat(String raw) {
        if (raw == null || raw.isBlank()) {
            return TranslationFormatEnumVO.PLAIN;
        }
        try {
            return TranslationFormatEnumVO.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "invalid format: " + raw);
        }
    }

    private static TranslationSourceEnumVO parseSource(String raw) {
        if (raw == null || raw.isBlank()) {
            return TranslationSourceEnumVO.HUMAN;
        }
        try {
            return TranslationSourceEnumVO.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "invalid source: " + raw);
        }
    }
}
