package vip.changpeng.myi18n.domain.catalog.service.key;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.IKeyRepository;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.INamespaceRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateBackEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyLifecycleEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.KeyTypeEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationSourceEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationStatusEnumVO;
import vip.changpeng.myi18n.domain.catalog.service.IKeyService;
import vip.changpeng.myi18n.domain.catalog.service.key.factory.KeyValidateFilterFactory;
import vip.changpeng.myi18n.domain.catalog.service.key.filter.IKeyRuleFilter;
import vip.changpeng.myi18n.domain.shared.model.valobj.LocaleTagVO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
public class KeyServiceImpl implements IKeyService {

    private static final String DEFAULT_OPERATOR = "admin";

    @Resource
    private IKeyRepository keyRepository;
    @Resource
    private INamespaceRepository namespaceRepository;
    @Resource
    private KeyValidateFilterFactory filterFactory;

    @Override
    public List<KeyAggregate> list(String namespace) {
        if (namespace == null || namespace.isBlank()) {
            return keyRepository.listForSnapshot();
        }
        return keyRepository.listByNamespace(namespace.trim());
    }

    @Override
    public KeyAggregate get(Long id) {
        return require(id);
    }

    @Override
    public KeyAggregate getByFullKey(String fullKey) {
        return keyRepository.findByFullKey(fullKey)
                .orElseThrow(() -> new AppException(ResponseCode.KEY_NOT_FOUND, "key not found: " + fullKey));
    }

    @Override
    public KeyAggregate save(KeyValidateCommandEntity command) {
        String operator = operatorOf(command.getOperator());
        KeyAggregate existing = command.getId() == null ? null : require(command.getId());

        if (command.getMaxLength() == null && existing != null) {
            command.setMaxLength(existing.getMaxLength());
        }
        if (command.getKeyType() == null) {
            command.setKeyType(existing == null ? KeyTypeEnumVO.UI.name() : existing.getKeyType().name());
        } else {
            command.setKeyType(parseKeyType(command.getKeyType()).name());
        }

        List<TranslationEntity> merged;
        if (command.getTranslations() == null) {
            merged = existing == null ? new ArrayList<>() : new ArrayList<>(existing.getTranslations());
        } else {
            merged = mergeTranslations(existing, command.getTranslations(), operator);
        }
        command.setTranslations(merged);

        KeyValidateBackEntity back = new KeyValidateBackEntity();
        for (IKeyRuleFilter filter : filterFactory.chain()) {
            filter.doFilter(command, back);
        }

        String fullKey = command.getNamespace() + "." + command.getModule() + "." + command.getName();
        if (existing == null) {
            requireRegisteredNamespace(command.getNamespace());
            if (keyRepository.existsByFullKey(fullKey)) {
                throw new AppException(ResponseCode.CONFLICT, "key already exists: " + fullKey);
            }
        } else if (!existing.getFullKey().equals(fullKey)) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "key cannot be renamed: " + existing.getFullKey());
        }

        LocalDateTime now = LocalDateTime.now();
        KeyAggregate aggregate = existing == null
                ? KeyAggregate.builder().lifecycle(KeyLifecycleEnumVO.ACTIVE).rowVersion(0)
                .createdBy(operator).createTime(now).build()
                : existing;
        aggregate.setNamespace(command.getNamespace());
        aggregate.setModule(command.getModule());
        aggregate.setName(command.getName());
        aggregate.setFullKey(fullKey);
        aggregate.setKeyType(KeyTypeEnumVO.valueOf(command.getKeyType()));
        aggregate.setDescription(nullToEmpty(command.getDescription()));
        aggregate.setContext(nullToEmpty(command.getContext()));
        aggregate.setMaxLength(command.getMaxLength() == null ? 0 : command.getMaxLength());
        aggregate.setTranslations(merged);
        aggregate.setPlaceholderSig(back.getSignature().encode());
        aggregate.setUpdatedBy(operator);
        aggregate.setUpdateTime(now);

        Long id = keyRepository.save(aggregate);
        return require(id);
    }

    @Override
    public KeyAggregate upsertTranslation(Long keyId, TranslationEntity translation, String operator) {
        KeyAggregate existing = require(keyId);
        String op = operatorOf(operator);
        List<TranslationEntity> merged = mergeTranslations(existing, List.of(translation), op);
        TranslationEntity changed = merged.get(0);
        List<TranslationEntity> all = new ArrayList<>(existing.getTranslations());
        all.removeIf(t -> t.scopeKey().equals(changed.scopeKey()));
        all.add(changed);
        return save(commandOf(existing, all, op));
    }

    @Override
    public KeyAggregate review(Long keyId, String locale, String operator) {
        KeyAggregate existing = require(keyId);
        String normalized = LocaleTagVO.parse(locale).getTag();
        TranslationEntity target = existing.translationOf(normalized)
                .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND, "translation not found: " + normalized));
        String op = operatorOf(operator);
        target.setStatus(TranslationStatusEnumVO.REVIEWED);
        target.setUpdatedBy(op);
        target.setUpdateTime(LocalDateTime.now());
        existing.setUpdatedBy(op);
        existing.setUpdateTime(LocalDateTime.now());
        keyRepository.save(existing);
        return require(keyId);
    }

    @Override
    public KeyAggregate deprecate(Long keyId, String operator) {
        KeyAggregate existing = require(keyId);
        String op = operatorOf(operator);
        existing.deprecate();
        existing.setUpdatedBy(op);
        existing.setUpdateTime(LocalDateTime.now());
        keyRepository.save(existing);
        return require(keyId);
    }

    /**
     * 新词条必须落在已注册且启用的命名空间下，避免产生无命名空间策略的孤儿词条。
     */
    private void requireRegisteredNamespace(String namespace) {
        NamespaceAggregate ns = namespaceRepository.findByName(namespace)
                .orElseThrow(() -> new AppException(ResponseCode.ILLEGAL_PARAMETER,
                        "namespace not registered: " + namespace));
        if (!Boolean.TRUE.equals(ns.getEnabled())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "namespace disabled: " + namespace);
        }
    }

    private KeyAggregate require(Long id) {
        if (id == null) {
            throw new AppException(ResponseCode.KEY_NOT_FOUND, "key id is required");
        }
        return keyRepository.findById(id)
                .orElseThrow(() -> new AppException(ResponseCode.KEY_NOT_FOUND, "key not found: " + id));
    }

    /**
     * 合并译文：值/格式未变保留原状态（含已审校），变化则回到 DRAFT。
     */
    private List<TranslationEntity> mergeTranslations(KeyAggregate existing, List<TranslationEntity> incoming, String operator) {
        Map<String, TranslationEntity> oldByScope = new LinkedHashMap<>();
        if (existing != null && existing.getTranslations() != null) {
            for (TranslationEntity t : existing.getTranslations()) {
                oldByScope.put(t.scopeKey(), t);
            }
        }
        LocalDateTime now = LocalDateTime.now();
        List<TranslationEntity> merged = new ArrayList<>();
        for (TranslationEntity in : incoming) {
            TranslationEntity normalized = normalizeIncoming(in, operator, now);
            TranslationEntity old = oldByScope.get(normalized.scopeKey());
            if (old != null && Objects.equals(old.getValue(), normalized.getValue())
                    && old.getFormat() == normalized.getFormat()) {
                old.setUpdatedBy(operator);
                old.setUpdateTime(now);
                merged.add(old);
            } else {
                if (old != null) {
                    normalized.setId(old.getId());
                }
                merged.add(normalized);
            }
        }
        return merged;
    }

    private TranslationEntity normalizeIncoming(TranslationEntity in, String operator, LocalDateTime now) {
        String locale = LocaleTagVO.parse(Objects.requireNonNullElse(in.getLocale(), "")).getTag();
        return TranslationEntity.builder()
                .id(null)
                .keyId(in.getKeyId())
                .locale(locale)
                .channel(Objects.requireNonNullElse(in.getChannel(), "").trim())
                .tenant(Objects.requireNonNullElse(in.getTenant(), "").trim())
                .value(in.getValue())
                .format(in.getFormat() == null ? TranslationFormatEnumVO.PLAIN : in.getFormat())
                .status(TranslationStatusEnumVO.DRAFT)
                .source(in.getSource() == null ? TranslationSourceEnumVO.HUMAN : in.getSource())
                .updatedBy(operator)
                .updateTime(now)
                .build();
    }

    private KeyValidateCommandEntity commandOf(KeyAggregate aggregate, List<TranslationEntity> translations, String operator) {
        return KeyValidateCommandEntity.builder()
                .id(aggregate.getId())
                .namespace(aggregate.getNamespace())
                .module(aggregate.getModule())
                .name(aggregate.getName())
                .keyType(aggregate.getKeyType().name())
                .description(aggregate.getDescription())
                .context(aggregate.getContext())
                .maxLength(aggregate.getMaxLength())
                .translations(translations)
                .operator(operator)
                .build();
    }

    private static KeyTypeEnumVO parseKeyType(String raw) {
        try {
            return KeyTypeEnumVO.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "invalid keyType: " + raw);
        }
    }

    private static String operatorOf(String operator) {
        return operator == null || operator.isBlank() ? DEFAULT_OPERATOR : operator.trim();
    }

    private static String nullToEmpty(String v) {
        return v == null ? "" : v;
    }
}
