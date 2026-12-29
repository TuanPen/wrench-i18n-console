package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.SimulateSamplePO;

import java.util.List;

@Mapper
public interface ISimulateSampleDao {

    int insert(SimulateSamplePO po);

    int update(SimulateSamplePO po);

    int delete(@Param("id") Long id);

    List<SimulateSamplePO> selectRecent(@Param("limit") int limit);

    SimulateSamplePO selectById(@Param("id") Long id);
}
