package vip.changpeng.myi18n.domain.collab.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 站内消息 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserMessageEntity {
    private Long id;
    private String userName;
    private String title;
    private String content;
    /** SYSTEM / TASK_ASSIGN / TASK_REMIND */
    private String msgType;
    /** REVIEW_TASK 等业务类型 */
    private String bizType;
    private Long bizId;
    /** 0 未读 / 1 已读 */
    private Integer readFlag;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
