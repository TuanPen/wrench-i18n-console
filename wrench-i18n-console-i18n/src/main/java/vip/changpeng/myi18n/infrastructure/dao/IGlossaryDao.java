package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.GlossaryTermPO;

import java.util.List;

@Mapper
public interface IGlossaryDao {
    List<GlossaryTermPO> selectList(@Param("namespace") String namespace, @Param("locale") String locale);
    GlossaryTermPO selectById(@Param("id") Long id);
    int insert(GlossaryTermPO po);
    int update(GlossaryTermPO po);
    int delete(@Param("id") Long id);
}
