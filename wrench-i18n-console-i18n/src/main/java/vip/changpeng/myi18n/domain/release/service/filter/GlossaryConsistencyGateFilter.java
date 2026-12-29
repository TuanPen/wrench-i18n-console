package vip.changpeng.myi18n.domain.release.service.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.collab.model.entity.GlossaryTermEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;

import java.util.List;

/**
 * 术语优先：优选术语在默认语言译文中出现时，目标语言译文必须包含指定目标术语。
 */
@Component
public class GlossaryConsistencyGateFilter implements IReleaseGateFilter {

    @Override
    public void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back) {
        List<GlossaryTermEntity> glossary = command.getGlossary();
        if (glossary == null || glossary.isEmpty() || command.getKeys() == null) {
            return;
        }
        String sourceLocale = command.getDefaultLocale();
        for (GlossaryTermEntity term : glossary) {
            if (term == null || !Boolean.TRUE.equals(term.getPreferred())
                    || isBlank(term.getNamespace()) || isBlank(term.getSourceTerm())
                    || isBlank(term.getLocale()) || isBlank(term.getTargetTerm())) {
                continue;
            }
            for (KeyAggregate key : command.getKeys()) {
                if (key == null || !term.getNamespace().equals(key.getNamespace())) {
                    continue;
                }
                String sourceText = value(key, sourceLocale);
                if (sourceText == null || !sourceText.contains(term.getSourceTerm())) {
                    continue;
                }
                String targetText = value(key, term.getLocale());
                if (targetText != null && !targetText.contains(term.getTargetTerm())) {
                    back.addError("术语校验失败：" + key.getFullKey() + "[" + term.getLocale()
                            + "] 应包含术语 '" + term.getTargetTerm() + "'（源术语 '" + term.getSourceTerm() + "'）");
                }
            }
        }
    }

    private static String value(KeyAggregate key, String locale) {
        if (key.getTranslations() == null) {
            return null;
        }
        for (TranslationEntity t : key.getTranslations()) {
            if (locale.equals(t.getLocale()) && (t.getChannel() == null || t.getChannel().isBlank())
                    && (t.getTenant() == null || t.getTenant().isBlank())) {
                return t.getValue();
            }
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
