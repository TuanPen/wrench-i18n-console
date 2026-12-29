package vip.changpeng.myi18n.domain.catalog.service.key.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateBackEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationSourceEnumVO;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationStatusEnumVO;
import vip.changpeng.myi18n.domain.shared.model.valobj.LocaleTagVO;
import vip.changpeng.myi18n.domain.shared.model.valobj.MessageTemplateVO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.util.Objects;

/**
 * 译文规范化与语法校验：locale 规范化、默认值补齐、ICU 模板可解析、非空、长度不超模板上限。
 */
@Component
public class TemplateSyntaxFilter implements IKeyRuleFilter {

    @Override
    public void doFilter(KeyValidateCommandEntity command, KeyValidateBackEntity back) {
        if (command.getTranslations() == null) {
            return;
        }
        for (TranslationEntity translation : command.getTranslations()) {
            String locale = LocaleTagVO.parse(Objects.requireNonNullElse(translation.getLocale(), "")).getTag();
            translation.setLocale(locale);
            translation.setChannel(Objects.requireNonNullElse(translation.getChannel(), "").trim());
            translation.setTenant(Objects.requireNonNullElse(translation.getTenant(), "").trim());
            if (translation.getFormat() == null) {
                translation.setFormat(TranslationFormatEnumVO.PLAIN);
            }
            if (translation.getStatus() == null) {
                translation.setStatus(TranslationStatusEnumVO.DRAFT);
            }
            if (translation.getSource() == null) {
                translation.setSource(TranslationSourceEnumVO.HUMAN);
            }
            String value = translation.getValue();
            if (value == null || value.isBlank()) {
                throw new AppException(ResponseCode.INVALID_TEMPLATE, "translation value is blank, locale: " + locale);
            }
            if (value.length() > MessageTemplateVO.MAX_LENGTH) {
                throw new AppException(ResponseCode.INVALID_TEMPLATE,
                        "translation exceeds " + MessageTemplateVO.MAX_LENGTH + " chars, locale: " + locale);
            }
            if (translation.getFormat() == TranslationFormatEnumVO.ICU) {
                try {
                    MessageTemplateVO.parse(value);
                } catch (IllegalArgumentException e) {
                    throw new AppException(ResponseCode.INVALID_TEMPLATE, "locale " + locale + ": " + e.getMessage());
                }
            }
        }
    }
}
