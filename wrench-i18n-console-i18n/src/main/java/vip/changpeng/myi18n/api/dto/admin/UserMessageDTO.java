package vip.changpeng.myi18n.api.dto.admin;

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
public class UserMessageDTO {
    private Long id;
    private String userName;
    private String title;
    private String content;
    /** SYSTEM / TASK_ASSIGN / TASK_REMIND */
    private String msgType;
    /** REVIEW_TASK 等业务类型 */
    private String bizType;
    private Long bizId;
    private Boolean read;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
