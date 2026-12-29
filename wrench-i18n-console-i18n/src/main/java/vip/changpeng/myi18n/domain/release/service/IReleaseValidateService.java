package vip.changpeng.myi18n.domain.release.service;

import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;

public interface IReleaseValidateService {

    ReleaseValidateBackEntity validate(ReleaseValidateCommandEntity command);
}
