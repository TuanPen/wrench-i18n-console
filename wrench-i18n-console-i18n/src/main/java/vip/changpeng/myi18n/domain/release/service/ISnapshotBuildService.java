package vip.changpeng.myi18n.domain.release.service;

import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotBuildResultVO;

public interface ISnapshotBuildService {

    SnapshotBuildResultVO build(ReleaseValidateCommandEntity command, long version);
}
