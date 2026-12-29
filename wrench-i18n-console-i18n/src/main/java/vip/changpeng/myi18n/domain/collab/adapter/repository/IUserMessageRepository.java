package vip.changpeng.myi18n.domain.collab.adapter.repository;

import vip.changpeng.myi18n.domain.collab.model.entity.UserMessageEntity;

import java.util.List;
import java.util.Optional;

/** 站内消息仓储 */
public interface IUserMessageRepository {

    List<UserMessageEntity> list(String userName, boolean unreadOnly, int limit);

    long countUnread(String userName);

    Optional<UserMessageEntity> findById(Long id);

    long save(UserMessageEntity entity);

    void update(UserMessageEntity entity);

    int markRead(Long id, String userName);

    int markAllRead(String userName);

    /** 将某个业务对象关联的消息全部标为已读 */
    int markReadByBiz(String bizType, Long bizId);

    /** 查询某业务对象最近一条消息 */
    Optional<UserMessageEntity> findLatestByBiz(String userName, String bizType, Long bizId);

    /** 查询某业务对象最近一条未读提醒消息 */
    Optional<UserMessageEntity> findUnreadReminder(String userName, String bizType, Long bizId, String msgType);
}
