package vip.changpeng.myi18n.infrastructure.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vip.changpeng.myi18n.infrastructure.dao.po.UserMessagePO;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface IUserMessageDao {
    List<UserMessagePO> selectList(@Param("userName") String userName, @Param("unreadOnly") boolean unreadOnly,
                                   @Param("limit") int limit);
    long countUnread(@Param("userName") String userName);
    UserMessagePO selectById(@Param("id") Long id);
    int insert(UserMessagePO po);
    int update(UserMessagePO po);
    int markRead(@Param("id") Long id, @Param("userName") String userName, @Param("readTime") LocalDateTime readTime);
    int markAllRead(@Param("userName") String userName, @Param("readTime") LocalDateTime readTime);
    int markReadByBiz(@Param("bizType") String bizType, @Param("bizId") Long bizId, @Param("readTime") LocalDateTime readTime);
    UserMessagePO selectLatestByBiz(@Param("userName") String userName, @Param("bizType") String bizType,
                                    @Param("bizId") Long bizId);
    UserMessagePO selectUnreadReminder(@Param("userName") String userName, @Param("bizType") String bizType,
                                       @Param("bizId") Long bizId, @Param("msgType") String msgType);
}
