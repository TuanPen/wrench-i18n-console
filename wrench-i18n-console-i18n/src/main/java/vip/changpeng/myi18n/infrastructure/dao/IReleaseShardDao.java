package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleaseShardPO;

import java.util.List;

@Mapper
public interface IReleaseShardDao {

    int batchInsert(@Param("list") List<ReleaseShardPO> list);

    List<ReleaseShardPO> selectByVersion(@Param("version") long version);
}
