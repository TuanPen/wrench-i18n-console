package vip.changpeng.myi18n.domain.catalog.model.aggregate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;
import vip.changpeng.myi18n.domain.shared.model.valobj.LocaleTagVO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 语言注册聚合：校验标签合法、别名互斥、回退父级存在且启用、回退不成环。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocaleRegistryAggregate {

    @Builder.Default
    private List<LocaleEntity> locales = new ArrayList<>();

    public List<LocaleEntity> enabledLocales() {
        if (locales == null) {
            return List.of();
        }
        return locales.stream().filter(l -> Boolean.TRUE.equals(l.getEnabled())).toList();
    }

    public Optional<LocaleEntity> find(String localeTag) {
        if (locales == null || localeTag == null) {
            return Optional.empty();
        }
        return locales.stream().filter(l -> localeTag.equals(l.getLocaleTag())).findFirst();
    }

    public List<String> enabledTags() {
        return enabledLocales().stream().map(LocaleEntity::getLocaleTag).toList();
    }

    public void assertValid() {
        if (locales == null || locales.isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "locale registry is empty");
        }
        Map<String, LocaleEntity> byTag = new HashMap<>();
        Set<String> usedNames = new HashSet<>();
        for (LocaleEntity locale : locales) {
            LocaleTagVO parsed = LocaleTagVO.parse(locale.getLocaleTag());
            String tag = parsed.getTag();
            locale.setLocaleTag(tag);
            if (byTag.put(tag, locale) != null) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "duplicate locale tag: " + tag);
            }
            if (!usedNames.add(tag.toLowerCase())) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "locale tag conflicts with alias: " + tag);
            }
        }
        for (LocaleEntity locale : locales) {
            for (String alias : splitAliases(locale.getAliasCodes())) {
                String key = alias.toLowerCase();
                if (!usedNames.add(key)) {
                    throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "alias conflicts: " + alias);
                }
            }
        }
        for (LocaleEntity locale : locales) {
            String fallback = locale.getFallback();
            if (fallback == null || fallback.isBlank()) {
                continue;
            }
            String normalized = LocaleTagVO.parse(fallback).getTag();
            locale.setFallback(normalized);
            LocaleEntity parent = byTag.get(normalized);
            if (parent == null) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "fallback not found: " + normalized);
            }
            if (normalized.equals(locale.getLocaleTag())) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "fallback cycle: " + normalized);
            }
            if (!Boolean.TRUE.equals(parent.getEnabled())) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "fallback locale disabled: " + normalized);
            }
        }
        for (LocaleEntity locale : locales) {
            Set<String> seen = new HashSet<>();
            LocaleEntity cursor = locale;
            while (cursor != null && cursor.getFallback() != null && !cursor.getFallback().isBlank()) {
                if (!seen.add(cursor.getLocaleTag())) {
                    throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "fallback cycle at: " + cursor.getLocaleTag());
                }
                cursor = byTag.get(cursor.getFallback());
            }
        }
        long enabled = locales.stream().filter(l -> Boolean.TRUE.equals(l.getEnabled())).count();
        if (enabled == 0) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "at least one locale must be enabled");
        }
    }

    public static List<String> splitAliases(String aliasCodes) {
        if (aliasCodes == null || aliasCodes.isBlank()) {
            return List.of();
        }
        List<String> aliases = new ArrayList<>();
        for (String part : aliasCodes.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                aliases.add(trimmed);
            }
        }
        return aliases;
    }
}
