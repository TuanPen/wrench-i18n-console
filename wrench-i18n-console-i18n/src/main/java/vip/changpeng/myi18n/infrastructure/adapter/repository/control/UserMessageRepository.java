package vip.changpeng.myi18n.infrastructure.adapter.repository.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import vip.changpeng.myi18n.domain.collab.adapter.repository.IUserMessageRepository;
import vip.changpeng.myi18n.domain.collab.model.entity.UserMessageEntity;
import vip.changpeng.myi18n.infrastructure.dao.IUserMessageDao;
import vip.changpeng.myi18n.infrastructure.dao.po.UserMessagePO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class UserMessageRepository implements IUserMessageRepository {

    @Resource
    private IUserMessageDao userMessageDao;

    @Override
    public List<UserMessageEntity> list(String userName, boolean unreadOnly, int limit) {
        return userMessageDao.selectList(userName, unreadOnly, limit).stream().map(this::toEntity).toList();
    }

    @Override
    public long countUnread(String userName) {
        return userMessageDao.countUnread(userName);
    }

    @Override
    public Optional<UserMessageEntity> findById(Long id) {
        return id == null ? Optional.empty()
                : Optional.ofNullable(userMessageDao.selectById(id)).map(this::toEntity);
    }

    @Override
    public long save(UserMessageEntity e) {
        UserMessagePO po = toPO(e);
        userMessageDao.insert(po);
        return po.getId();
    }

    @Override
    public void update(UserMessageEntity e) {
        userMessageDao.update(toPO(e));
    }

    @Override
    public int markRead(Long id, String userName) {
        return userMessageDao.markRead(id, userName, LocalDateTime.now());
    }

    @Override
    public int markAllRead(String userName) {
        return userMessageDao.markAllRead(userName, LocalDateTime.now());
    }

    @Override
    public int markReadByBiz(String bizType, Long bizId) {
        return userMessageDao.markReadByBiz(bizType, bizId, LocalDateTime.now());
    }

    @Override
    public Optional<UserMessageEntity> findLatestByBiz(String userName, String bizType, Long bizId) {
        return Optional.ofNullable(userMessageDao.selectLatestByBiz(userName, bizType, bizId)).map(this::toEntity);
    }

    @Override
    public Optional<UserMessageEntity> findUnreadReminder(String userName, String bizType, Long bizId, String msgType) {
        return Optional.ofNullable(userMessageDao.selectUnreadReminder(userName, bizType, bizId, msgType))
                .map(this::toEntity);
    }

    private UserMessagePO toPO(UserMessageEntity e) {
        return UserMessagePO.builder()
                .id(e.getId()).userName(e.getUserName()).title(e.getTitle()).content(e.getContent())
                .msgType(e.getMsgType()).bizType(e.getBizType()).bizId(e.getBizId())
                .readFlag(e.getReadFlag() == null ? 0 : e.getReadFlag())
                .createTime(e.getCreateTime()).updateTime(e.getUpdateTime()).build();
    }

    private UserMessageEntity toEntity(UserMessagePO p) {
        return UserMessageEntity.builder()
                .id(p.getId()).userName(p.getUserName()).title(p.getTitle()).content(p.getContent())
                .msgType(p.getMsgType()).bizType(p.getBizType()).bizId(p.getBizId())
                .readFlag(p.getReadFlag() == null ? 0 : p.getReadFlag())
                .createTime(p.getCreateTime()).updateTime(p.getUpdateTime()).build();
    }
}
