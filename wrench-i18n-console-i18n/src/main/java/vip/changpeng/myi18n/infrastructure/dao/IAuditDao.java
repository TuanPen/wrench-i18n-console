package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.AuditLogPO;

import java.util.List;

@Mapper
public interface IAuditDao {

    int insert(AuditLogPO po);

    List<AuditLogPO> selectRecent(@Param("limit") int limit);
}
