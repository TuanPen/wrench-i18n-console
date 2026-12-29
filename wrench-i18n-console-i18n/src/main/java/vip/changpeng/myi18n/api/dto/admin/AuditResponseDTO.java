package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 审计记录返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditResponseDTO {

    private Long id;
    private String targetType;
    private String targetId;
    private String action;
    private String beforeJson;
    private String afterJson;
    private String operator;
    private String traceId;
    private java.time.LocalDateTime createTime;
}
