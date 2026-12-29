package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleasePO;

import java.util.List;

@Mapper
public interface IReleaseDao {

    Long selectMaxVersion();

    int insert(ReleasePO po);

    int updateStatus(ReleasePO po);

    ReleasePO selectByVersion(@Param("version") long version);

    List<ReleasePO> selectAllByScope(@Param("scope") String scope);

    List<ReleasePO> selectReady();
}
