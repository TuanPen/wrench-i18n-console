package vip.changpeng.myi18n.domain.release.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 发布审批与定时发布记录：草稿指纹用于确认审批后的内容未被修改。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseApprovalEntity {

    private Long id;
    private String scope;
    /** PENDING / APPROVED / REJECTED / USED / CANCELLED */
    private String status;
    private String draftFingerprint;
    private String note;
    private String requestedBy;
    private LocalDateTime requestedAt;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String approvalNote;
    private LocalDateTime publishAt;
    /** SCHEDULED / EXECUTED / FAILED */
    private String scheduleStatus;
    private String scheduleError;
}
