package vip.changpeng.myi18n.domain.catalog.service.key.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateBackEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.shared.model.valobj.MessageTemplateVO;
import vip.changpeng.myi18n.domain.shared.model.valobj.PlaceholderSignatureVO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

/**
 * 同一 key 各语言译文的占位符签名必须一致（参数名 + 种类）；PLAIN 视为无参数。
 */
@Component
public class PlaceholderConsistencyFilter implements IKeyRuleFilter {

    @Override
    public void doFilter(KeyValidateCommandEntity command, KeyValidateBackEntity back) {
        if (command.getTranslations() == null || command.getTranslations().isEmpty()) {
            back.setSignature(PlaceholderSignatureVO.empty());
            return;
        }
        PlaceholderSignatureVO first = null;
        String firstLocale = null;
        for (TranslationEntity translation : command.getTranslations()) {
            PlaceholderSignatureVO signature = translation.getFormat() == TranslationFormatEnumVO.ICU
                    ? MessageTemplateVO.parse(translation.getValue()).getSignature()
                    : PlaceholderSignatureVO.empty();
            if (first == null) {
                first = signature;
                firstLocale = translation.getLocale();
            } else if (!first.equals(signature)) {
                throw new AppException(ResponseCode.PLACEHOLDER_MISMATCH,
                        "placeholder mismatch between " + firstLocale + " and " + translation.getLocale());
            }
        }
        back.setSignature(first);
    }
}
