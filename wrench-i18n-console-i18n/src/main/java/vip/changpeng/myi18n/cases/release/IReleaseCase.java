package vip.changpeng.myi18n.cases.release;

import vip.changpeng.myi18n.api.dto.admin.AuditResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.PointerResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseApprovalResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseDiffDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ValidationReportDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface IReleaseCase {

    ValidationReportDTO validate(String scope);

    ReleaseResponseDTO publish(String scope, String operator, String note);

    ReleaseResponseDTO publish(String scope, String operator, String note, Long approvalId);

    ReleaseResponseDTO rollback(String scope, Long targetVersion, String reason, String operator);

    List<ReleaseResponseDTO> list(String scope);

    ReleaseResponseDTO detail(String scope, Long version);

    PointerResponseDTO pointer(String scope);

    ReleaseDiffDTO diff(String scope, Long fromVersion, Long toVersion);

    ReleaseDiffDTO draftDiff(String scope, Long baseVersion);

    void emergency(String scope, boolean disabled, String reason, LocalDateTime until, String operator);

    boolean autoRecoverEmergency();

    List<ReleaseApprovalResponseDTO> listApprovals(String scope, int limit);

    ReleaseApprovalResponseDTO submitApproval(String scope, String operator, String note, LocalDateTime publishAt);

    ReleaseApprovalResponseDTO approveApproval(Long id, String note, String operator);

    ReleaseApprovalResponseDTO rejectApproval(Long id, String note, String operator);

    ReleaseApprovalResponseDTO cancelApproval(Long id, String operator);

    int executeDueSchedules();

    List<AuditResponseDTO> audits(int limit);
}
