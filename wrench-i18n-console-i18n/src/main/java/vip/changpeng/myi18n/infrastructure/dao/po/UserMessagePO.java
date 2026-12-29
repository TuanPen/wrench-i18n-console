package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 站内消息表 PO */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserMessagePO {
    private Long id;
    private String userName;
    private String title;
    private String content;
    private String msgType;
    private String bizType;
    private Long bizId;
    private Integer readFlag;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
