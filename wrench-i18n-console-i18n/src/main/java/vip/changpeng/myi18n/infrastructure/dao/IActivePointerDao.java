package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.ActivePointerPO;

@Mapper
public interface IActivePointerDao {

    ActivePointerPO selectByScope(@Param("scope") String scope);

    int insertIgnore(@Param("scope") String scope, @Param("operator") String operator);

    int casActive(@Param("scope") String scope,
                  @Param("expectVersion") long expectVersion,
                  @Param("newVersion") long newVersion,
                  @Param("operator") String operator);

    int updateEmergency(@Param("scope") String scope,
                        @Param("disabled") int disabled,
                        @Param("reason") String reason,
                        @Param("until") java.time.LocalDateTime until,
                        @Param("operator") String operator);
}
