package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.ReleaseScopePO;

import java.util.List;

@Mapper
public interface IReleaseScopeDao {
    List<ReleaseScopePO> selectAll();
    ReleaseScopePO selectByScope(@Param("scope") String scope);
    int insert(ReleaseScopePO po);
    int update(ReleaseScopePO po);
    int delete(@Param("scope") String scope);
}
