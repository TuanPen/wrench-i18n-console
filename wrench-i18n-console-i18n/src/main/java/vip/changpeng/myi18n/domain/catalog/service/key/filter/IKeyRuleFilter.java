package vip.changpeng.myi18n.domain.catalog.service.key.filter;

import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateBackEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.KeyValidateCommandEntity;

public interface IKeyRuleFilter {

    void doFilter(KeyValidateCommandEntity command, KeyValidateBackEntity back);
}
