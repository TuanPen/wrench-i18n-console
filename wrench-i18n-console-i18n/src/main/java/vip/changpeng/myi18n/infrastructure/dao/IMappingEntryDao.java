package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.MappingEntryPO;

import java.util.List;

@Mapper
public interface IMappingEntryDao {

    List<MappingEntryPO> selectBySetId(@Param("setId") String setId);

    List<MappingEntryPO> selectAll();

    int deleteBySetId(@Param("setId") String setId);

    int batchInsert(@Param("list") List<MappingEntryPO> list);
}
