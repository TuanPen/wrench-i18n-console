package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.admin.GlossaryTermDTO;
import vip.changpeng.myi18n.api.dto.admin.MachineTranslateRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.MachineTranslateResultDTO;
import vip.changpeng.myi18n.api.dto.admin.MemoryHitDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskSaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskStatsDTO;
import vip.changpeng.myi18n.api.dto.admin.UserMessageDTO;
import vip.changpeng.myi18n.cases.collab.ICollabCase;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.types.common.Response;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/collab")
public class CollabController {

    @Resource
    private ICollabCase collabCase;
    @Resource
    private IControlAuditCase auditCase;

    @GetMapping("/glossary")
    @PreAuthorize("@ss.hasPermi('i18n:collab:view')")
    public Response<List<GlossaryTermDTO>> glossary(@RequestParam(required = false) String namespace,
                                                    @RequestParam(required = false) String locale) {
        return Response.ok(collabCase.listGlossary(namespace, locale));
    }

    @PutMapping("/glossary")
    @PreAuthorize("@ss.hasPermi('i18n:collab:edit')")
    public Response<GlossaryTermDTO> saveGlossary(@RequestBody GlossaryTermDTO request,
                                                  @RequestHeader(value = "X-Operator", required = false) String operator) {
        GlossaryTermDTO result = collabCase.saveGlossary(request, operator);
        auditCase.record("GLOSSARY", String.valueOf(result.getId()),
                request.getId() == null ? "CREATE" : "UPDATE", null, result, operator);
        return Response.ok(result);
    }

    @DeleteMapping("/glossary/{id}")
    @PreAuthorize("@ss.hasPermi('i18n:collab:edit')")
    public Response<Void> deleteGlossary(@PathVariable Long id,
                                         @RequestHeader(value = "X-Operator", required = false) String operator) {
        collabCase.deleteGlossary(id);
        auditCase.record("GLOSSARY", String.valueOf(id), "DELETE", null, null, operator);
        return Response.ok();
    }

    @GetMapping("/memory")
    @PreAuthorize("@ss.hasPermi('i18n:collab:view')")
    public Response<List<MemoryHitDTO>> memory(@RequestParam String text,
                                               @RequestParam(required = false) String sourceLocale,
                                               @RequestParam(required = false) String targetLocale,
                                               @RequestParam(required = false, defaultValue = "20") int limit) {
        return Response.ok(collabCase.searchMemory(text, sourceLocale, targetLocale, limit));
    }

    @PostMapping("/mt")
    @PreAuthorize("@ss.hasPermi('i18n:collab:mt')")
    public Response<MachineTranslateResultDTO> mt(@RequestBody MachineTranslateRequestDTO request) {
        return Response.ok(collabCase.translateByMt(request));
    }

    @GetMapping("/review-tasks")
    @PreAuthorize("@ss.hasPermi('i18n:collab:view')")
    public Response<List<ReviewTaskDTO>> reviewTasks(@RequestParam(required = false) String status,
                                                     @RequestParam(required = false) String assignee,
                                                     @RequestParam(required = false, defaultValue = "100") int limit) {
        return Response.ok(collabCase.listReviewTasks(status, assignee, limit));
    }

    @GetMapping("/review-tasks/stats")
    @PreAuthorize("@ss.hasPermi('i18n:collab:view')")
    public Response<ReviewTaskStatsDTO> reviewTaskStats() {
        return Response.ok(collabCase.reviewTaskStats());
    }

    @PostMapping("/review-tasks")
    @PreAuthorize("@ss.hasPermi('i18n:collab:task')")
    public Response<ReviewTaskDTO> createReviewTask(@RequestBody ReviewTaskSaveRequestDTO request,
                                                    @RequestHeader(value = "X-Operator", required = false) String operator) {
        ReviewTaskDTO result = collabCase.createReviewTask(request, operator);
        auditCase.record("REVIEW_TASK", String.valueOf(result.getId()), "CREATE", null, result, operator);
        return Response.ok(result);
    }

    @PostMapping("/review-tasks/{id}/complete")
    @PreAuthorize("@ss.hasPermi('i18n:collab:task')")
    public Response<ReviewTaskDTO> completeReviewTask(@PathVariable Long id,
                                                      @RequestHeader(value = "X-Operator", required = false) String operator) {
        ReviewTaskDTO result = collabCase.completeReviewTask(id, operator);
        auditCase.record("REVIEW_TASK", String.valueOf(id), "COMPLETE", null, result, operator);
        return Response.ok(result);
    }

    @PostMapping("/review-tasks/{id}/cancel")
    @PreAuthorize("@ss.hasPermi('i18n:collab:task')")
    public Response<ReviewTaskDTO> cancelReviewTask(@PathVariable Long id,
                                                    @RequestHeader(value = "X-Operator", required = false) String operator) {
        ReviewTaskDTO result = collabCase.cancelReviewTask(id, operator);
        auditCase.record("REVIEW_TASK", String.valueOf(id), "CANCEL", null, result, operator);
        return Response.ok(result);
    }

    // ==================== 站内消息（任何登录用户只能看/操作自己的消息） ====================

    @GetMapping("/messages")
    public Response<List<UserMessageDTO>> messages(@RequestParam(required = false, defaultValue = "false") boolean unreadOnly,
                                                   @RequestParam(required = false, defaultValue = "20") int limit,
                                                   @RequestHeader(value = "X-Operator", required = false) String operator) {
        return Response.ok(collabCase.listMessages(operator, unreadOnly, limit));
    }

    @GetMapping("/messages/unread-count")
    public Response<Map<String, Long>> unreadMessageCount(@RequestHeader(value = "X-Operator", required = false) String operator) {
        return Response.ok(Map.of("count", collabCase.countUnreadMessages(operator)));
    }

    @PostMapping("/messages/{id}/read")
    public Response<Integer> markMessageRead(@PathVariable Long id,
                                             @RequestHeader(value = "X-Operator", required = false) String operator) {
        return Response.ok(collabCase.markMessageRead(id, operator));
    }

    @PostMapping("/messages/read-all")
    public Response<Integer> markAllMessagesRead(@RequestHeader(value = "X-Operator", required = false) String operator) {
        return Response.ok(collabCase.markAllMessagesRead(operator));
    }
}
