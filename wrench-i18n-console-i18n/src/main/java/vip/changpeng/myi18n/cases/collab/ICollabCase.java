package vip.changpeng.myi18n.cases.collab;

import vip.changpeng.myi18n.api.dto.admin.GlossaryTermDTO;
import vip.changpeng.myi18n.api.dto.admin.MachineTranslateRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.MachineTranslateResultDTO;
import vip.changpeng.myi18n.api.dto.admin.MemoryHitDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskSaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskStatsDTO;
import vip.changpeng.myi18n.api.dto.admin.UserMessageDTO;

import java.util.List;

/** 翻译协作：术语库、翻译记忆、机翻、审校任务 */
public interface ICollabCase {

    List<GlossaryTermDTO> listGlossary(String namespace, String locale);

    GlossaryTermDTO saveGlossary(GlossaryTermDTO request, String operator);

    void deleteGlossary(Long id);

    List<MemoryHitDTO> searchMemory(String text, String sourceLocale, String targetLocale, int limit);

    MachineTranslateResultDTO translateByMt(MachineTranslateRequestDTO request);

    List<ReviewTaskDTO> listReviewTasks(String status, String assignee, int limit);

    ReviewTaskDTO createReviewTask(ReviewTaskSaveRequestDTO request, String operator);

    ReviewTaskDTO completeReviewTask(Long id, String operator);

    ReviewTaskDTO cancelReviewTask(Long id, String operator);

    ReviewTaskStatsDTO reviewTaskStats();

    List<UserMessageDTO> listMessages(String userName, boolean unreadOnly, int limit);

    long countUnreadMessages(String userName);

    int markMessageRead(Long id, String userName);

    int markAllMessagesRead(String userName);

    /** 给未完成且在审校周期内的任务负责人发送提醒，返回本轮发出/更新的提醒条数 */
    int sendReviewTaskReminders();
}
