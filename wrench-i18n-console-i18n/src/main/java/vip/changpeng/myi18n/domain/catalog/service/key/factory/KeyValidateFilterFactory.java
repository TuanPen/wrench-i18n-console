package vip.changpeng.myi18n.domain.catalog.service.key.factory;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.service.key.filter.IKeyRuleFilter;
import vip.changpeng.myi18n.domain.catalog.service.key.filter.KeyFormatFilter;
import vip.changpeng.myi18n.domain.catalog.service.key.filter.LengthBudgetFilter;
import vip.changpeng.myi18n.domain.catalog.service.key.filter.PlaceholderConsistencyFilter;
import vip.changpeng.myi18n.domain.catalog.service.key.filter.TemplateSyntaxFilter;

import java.util.List;

/**
 * 词条保存前校验链：格式 → 模板语法 → 占位符一致 → 长度预算。
 */
@Component
public class KeyValidateFilterFactory {

    private final List<IKeyRuleFilter> filters;

    public KeyValidateFilterFactory(KeyFormatFilter formatFilter,
                                    TemplateSyntaxFilter syntaxFilter,
                                    PlaceholderConsistencyFilter consistencyFilter,
                                    LengthBudgetFilter lengthFilter) {
        this.filters = List.of(formatFilter, syntaxFilter, consistencyFilter, lengthFilter);
    }

    public List<IKeyRuleFilter> chain() {
        return filters;
    }
}
