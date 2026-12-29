package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 发布审批与定时发布表 PO */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseApprovalPO {
    /** 主键 */
    private Long id;
    /** 发布作用域 */
    private String scope;
    /** 状态：PENDING / APPROVED / REJECTED / USED / CANCELLED */
    private String status;
    /** 申请时的草稿内容指纹 */
    private String draftFingerprint;
    /** 申请说明 */
    private String note;
    /** 申请人 */
    private String requestedBy;
    /** 申请时间 */
    private LocalDateTime requestedAt;
    /** 审批人 */
    private String approvedBy;
    /** 审批时间 */
    private LocalDateTime approvedAt;
    /** 审批说明 */
    private String approvalNote;
    /** 定时发布时间 */
    private LocalDateTime publishAt;
    /** 定时任务状态：SCHEDULED / EXECUTED / FAILED */
    private String scheduleStatus;
    /** 定时任务失败原因 */
    private String scheduleError;
}
