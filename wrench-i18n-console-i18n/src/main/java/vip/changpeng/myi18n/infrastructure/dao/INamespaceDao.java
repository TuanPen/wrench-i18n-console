package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.NamespacePO;

import java.util.List;

@Mapper
public interface INamespaceDao {

    List<NamespacePO> selectAll();

    NamespacePO selectByName(@Param("namespace") String namespace);

    int upsert(NamespacePO po);
}
