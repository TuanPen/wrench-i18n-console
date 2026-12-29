package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import vip.changpeng.myi18n.infrastructure.dao.po.LocalePO;

import java.util.List;

@Mapper
public interface ILocaleDao {

    List<LocalePO> selectAll();

    int upsert(LocalePO po);
}
