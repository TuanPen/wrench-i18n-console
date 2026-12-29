package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.KeyPO;

import java.util.List;

@Mapper
public interface IKeyDao {

    int insert(KeyPO po);

    int update(KeyPO po);

    KeyPO selectById(@Param("id") Long id);

    KeyPO selectByFullKey(@Param("fullKey") String fullKey);

    int countByFullKey(@Param("fullKey") String fullKey);

    List<KeyPO> selectByNamespace(@Param("namespace") String namespace);

    List<KeyPO> selectAll();
}
