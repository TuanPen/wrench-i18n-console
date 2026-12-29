package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogPO {
    /** 主键 */
    private Long id;
    /** 对象类型 */
    private String targetType;
    /** 对象 id */
    private String targetId;
    /** 动作 */
    private String action;
    /** 变更前快照 JSON */
    private String beforeJson;
    /** 变更后快照 JSON */
    private String afterJson;
    /** 操作人 */
    private String operator;
    /** 链路 id */
    private String traceId;
    /** 创建时间 */
    private LocalDateTime createTime;
}
