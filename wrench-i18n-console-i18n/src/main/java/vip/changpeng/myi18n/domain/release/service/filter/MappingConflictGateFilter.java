package vip.changpeng.myi18n.domain.release.service.filter;

import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.types.exception.AppException;

@Component
public class MappingConflictGateFilter implements IReleaseGateFilter {

    @Override
    public void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back) {
        if (command.getMappingSets() == null) {
            return;
        }
        for (MappingSetAggregate set : command.getMappingSets()) {
            if (set == null) {
                continue;
            }
            try {
                set.normalizeAndValidate();
            } catch (AppException e) {
                back.addError("mapping set " + set.getId() + ": " + e.getMessage());
                continue;
            }
            if (set.getEntries() == null || set.getEntries().isEmpty()) {
                back.addWarning("mapping set " + set.getId() + " has no entries");
            }
        }
    }
}
