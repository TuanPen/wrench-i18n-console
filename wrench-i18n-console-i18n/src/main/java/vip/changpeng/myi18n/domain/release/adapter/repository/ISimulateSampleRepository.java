package vip.changpeng.myi18n.domain.release.adapter.repository;

import vip.changpeng.myi18n.domain.release.model.entity.SimulateSampleEntity;

import java.util.List;

public interface ISimulateSampleRepository {

    List<SimulateSampleEntity> list(int limit);

    SimulateSampleEntity save(SimulateSampleEntity entity);

    void delete(Long id);
}
