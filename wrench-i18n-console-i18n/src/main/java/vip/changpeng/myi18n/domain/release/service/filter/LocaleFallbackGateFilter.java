package vip.changpeng.myi18n.domain.release.service.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.types.exception.AppException;

@Component
public class LocaleFallbackGateFilter implements IReleaseGateFilter {

    @Override
    public void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back) {
        LocaleRegistryAggregate registry = command.getLocaleRegistry();
        if (registry == null) {
            back.addError("locale registry is missing");
            return;
        }
        try {
            registry.assertValid();
        } catch (AppException e) {
            back.addError(e.getMessage());
            return;
        }
        if (command.getDefaultLocale() == null || !registry.enabledTags().contains(command.getDefaultLocale())) {
            back.addError("default locale is not enabled: " + command.getDefaultLocale());
        }
    }
}
