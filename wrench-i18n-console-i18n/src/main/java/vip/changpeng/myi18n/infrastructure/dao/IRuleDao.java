package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.RulePO;

import java.util.List;

@Mapper
public interface IRuleDao {

    List<RulePO> selectByScope(@Param("scope") String scope);

    int deleteByScope(@Param("scope") String scope);

    int insert(RulePO po);
}
