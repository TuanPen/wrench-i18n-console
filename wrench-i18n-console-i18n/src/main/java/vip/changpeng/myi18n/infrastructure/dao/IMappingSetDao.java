package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.MappingSetPO;

import java.util.List;

@Mapper
public interface IMappingSetDao {

    List<MappingSetPO> selectAll();

    MappingSetPO selectById(@Param("id") String id);

    int upsert(MappingSetPO po);

    int deleteById(@Param("id") String id);
}
