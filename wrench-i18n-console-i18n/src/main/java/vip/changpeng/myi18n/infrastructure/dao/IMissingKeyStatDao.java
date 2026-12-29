package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.MissingKeyStatPO;

import java.util.List;

@Mapper
public interface IMissingKeyStatDao {

    int batchAccumulate(@Param("list") List<MissingKeyStatPO> list);

    List<MissingKeyStatPO> selectTop(@Param("namespace") String namespace, @Param("limit") int limit);
}
