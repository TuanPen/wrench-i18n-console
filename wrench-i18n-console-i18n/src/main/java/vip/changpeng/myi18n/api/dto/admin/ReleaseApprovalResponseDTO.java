package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 发布审批与定时发布记录 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseApprovalResponseDTO {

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
    /** 定时发布时间（为空表示审批通过后手动发布） */
    private LocalDateTime publishAt;
    /** 定时任务状态：SCHEDULED / EXECUTED / FAILED */
    private String scheduleStatus;
    private String scheduleError;
}
