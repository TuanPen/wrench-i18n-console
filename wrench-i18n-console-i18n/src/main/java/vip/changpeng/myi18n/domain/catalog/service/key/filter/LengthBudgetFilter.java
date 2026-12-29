package vip.changpeng.myi18n.domain.catalog.service.key.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateBackEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

/**
 * 译文长度预算校验：配置了 maxLength 时，任何语言译文不得超过。
 */
@Component
public class LengthBudgetFilter implements IKeyRuleFilter {

    @Override
    public void doFilter(KeyValidateCommandEntity command, KeyValidateBackEntity back) {
        if (command.getTranslations() == null || command.getMaxLength() == null || command.getMaxLength() <= 0) {
            return;
        }
        for (TranslationEntity translation : command.getTranslations()) {
            if (translation.getValue().length() > command.getMaxLength()) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER,
                        "translation exceeds maxLength " + command.getMaxLength() + ", locale: " + translation.getLocale());
            }
        }
    }
}
