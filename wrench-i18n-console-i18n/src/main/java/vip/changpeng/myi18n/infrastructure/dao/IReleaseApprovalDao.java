package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleaseApprovalPO;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface IReleaseApprovalDao {

    int insert(ReleaseApprovalPO po);

    ReleaseApprovalPO selectById(@Param("id") long id);

    List<ReleaseApprovalPO> selectByScope(@Param("scope") String scope, @Param("limit") int limit);

    List<ReleaseApprovalPO> selectDueScheduled(@Param("now") LocalDateTime now, @Param("limit") int limit);

    int update(ReleaseApprovalPO po);
}
