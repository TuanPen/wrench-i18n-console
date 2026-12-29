package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.TranslationPO;

import java.util.List;

@Mapper
public interface ITranslationDao {

    int upsert(TranslationPO po);

    List<TranslationPO> selectByKeyId(@Param("keyId") Long keyId);

    List<TranslationPO> selectAll();
}
