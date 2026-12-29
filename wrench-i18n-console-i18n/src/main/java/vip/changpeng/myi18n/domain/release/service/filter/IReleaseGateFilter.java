package vip.changpeng.myi18n.domain.release.service.filter;

import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;

public interface IReleaseGateFilter {

    void doFilter(ReleaseValidateCommandEntity command, ReleaseValidateBackEntity back);
}
