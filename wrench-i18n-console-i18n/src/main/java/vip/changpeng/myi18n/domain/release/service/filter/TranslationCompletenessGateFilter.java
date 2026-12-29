package vip.changpeng.myi18n.domain.release.service.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationStatusEnumVO;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 译文完整性：按语言统计缺失（警告）；requireReviewed=true 时未审校译文阻断发布。
 */
@Component
public class TranslationCompletenessGateFilter implements IReleaseGateFilter {

    @Override
    public void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back) {
        LocaleRegistryAggregate registry = command.getLocaleRegistry();
        List<String> locales = registry == null ? List.of() : registry.enabledTags();
        List<KeyAggregate> keys = command.getKeys();
        if (keys == null || keys.isEmpty()) {
            back.addWarning("no keys to publish");
            return;
        }
        Map<String, Integer> missing = new LinkedHashMap<>();
        for (String locale : locales) {
            missing.put(locale, 0);
        }
        boolean requireReviewed = Boolean.TRUE.equals(command.getRequireReviewed());
        for (KeyAggregate key : keys) {
            List<TranslationEntity> translations = key.getTranslations();
            if (translations == null || translations.isEmpty()) {
                back.addWarning("key has no translations: " + key.getFullKey());
                continue;
            }
            for (String locale : locales) {
                boolean present = translations.stream().anyMatch(t -> locale.equals(t.getLocale()));
                if (!present) {
                    missing.merge(locale, 1, Integer::sum);
                }
            }
            if (requireReviewed) {
                for (TranslationEntity t : translations) {
                    if (locales.contains(t.getLocale()) && t.getStatus() != TranslationStatusEnumVO.REVIEWED) {
                        back.addError("translation not reviewed: " + key.getFullKey() + "@" + t.getLocale());
                    }
                }
            }
        }
        for (Map.Entry<String, Integer> e : missing.entrySet()) {
            if (e.getValue() > 0) {
                back.addWarning("locale " + e.getKey() + " missing translations: " + e.getValue());
            }
        }
    }
}
