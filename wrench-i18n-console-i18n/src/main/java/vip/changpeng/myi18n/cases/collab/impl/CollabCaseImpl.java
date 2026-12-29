package vip.changpeng.myi18n.cases.collab.impl;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.api.dto.admin.GlossaryTermDTO;
import vip.changpeng.myi18n.api.dto.admin.MachineTranslateRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.MachineTranslateResultDTO;
import vip.changpeng.myi18n.api.dto.admin.MemoryHitDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskSaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskStatsDTO;
import vip.changpeng.myi18n.api.dto.admin.UserMessageDTO;
import vip.changpeng.myi18n.cases.collab.ICollabCase;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.IKeyRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationStatusEnumVO;
import vip.changpeng.myi18n.domain.collab.adapter.port.IMachineTranslationPort;
import vip.changpeng.myi18n.domain.collab.adapter.repository.IGlossaryRepository;
import vip.changpeng.myi18n.domain.collab.adapter.repository.IReviewTaskRepository;
import vip.changpeng.myi18n.domain.collab.adapter.repository.IUserMessageRepository;
import vip.changpeng.myi18n.domain.collab.model.entity.GlossaryTermEntity;
import vip.changpeng.myi18n.domain.collab.model.entity.ReviewTaskEntity;
import vip.changpeng.myi18n.domain.collab.model.entity.UserMessageEntity;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CollabCaseImpl implements ICollabCase {

    private static final String PENDING = "PENDING";
    private static final String DONE = "DONE";
    private static final String CANCELLED = "CANCELLED";
    private static final int MAX_MT_TEXTS = 20;
    private static final String BIZ_REVIEW_TASK = "REVIEW_TASK";
    private static final String MSG_TASK_ASSIGN = "TASK_ASSIGN";
    private static final String MSG_TASK_REMIND = "TASK_REMIND";
    private static final DateTimeFormatter DUE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Resource
    private IGlossaryRepository glossaryRepository;
    @Resource
    private IReviewTaskRepository reviewTaskRepository;
    @Resource
    private IKeyRepository keyRepository;
    @Resource
    private IMachineTranslationPort machineTranslationPort;
    @Resource
    private IUserMessageRepository userMessageRepository;

    /** 审校任务提醒间隔（分钟） */
    @Value("${wrench.i18n.control.collab.task-remind.interval-minutes:30}")
    private long remindIntervalMinutes;

    @Override
    public List<GlossaryTermDTO> listGlossary(String namespace, String locale) {
        return glossaryRepository.list(trimToNull(namespace), trimToNull(locale)).stream()
                .map(this::toGlossaryDTO).toList();
    }

    @Override
    public GlossaryTermDTO saveGlossary(GlossaryTermDTO request, String operator) {
        if (request == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "request is required");
        }
        String namespace = trimToNull(request.getNamespace());
        String sourceTerm = trimToNull(request.getSourceTerm());
        String locale = trimToNull(request.getLocale());
        String targetTerm = trimToNull(request.getTargetTerm());
        if (namespace == null || sourceTerm == null || locale == null || targetTerm == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER,
                    "namespace、sourceTerm、locale、targetTerm 均必填");
        }
        String op = operator == null || operator.isBlank() ? "admin" : operator.trim();
        LocalDateTime now = LocalDateTime.now();
        GlossaryTermEntity entity = GlossaryTermEntity.builder()
                .id(request.getId())
                .namespace(namespace)
                .sourceTerm(sourceTerm)
                .locale(locale)
                .targetTerm(targetTerm)
                .preferred(request.getPreferred() == null || request.getPreferred())
                .description(request.getDescription() == null ? "" : request.getDescription())
                .createdBy(op)
                .createTime(now)
                .updatedBy(op)
                .updateTime(now)
                .build();
        long id = glossaryRepository.save(entity);
        entity.setId(id);
        return toGlossaryDTO(entity);
    }

    @Override
    public void deleteGlossary(Long id) {
        if (id == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "id is required");
        }
        glossaryRepository.delete(id);
    }

    @Override
    public List<MemoryHitDTO> searchMemory(String text, String sourceLocale, String targetLocale, int limit) {
        String query = trimToNull(text);
        if (query == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "text is required");
        }
        String srcLocale = sourceLocale == null || sourceLocale.isBlank() ? "zh-CN" : sourceLocale.trim();
        String dstLocale = targetLocale == null || targetLocale.isBlank() ? "en-US" : targetLocale.trim();
        int safeLimit = Math.max(1, Math.min(limit <= 0 ? 20 : limit, 50));
        String needle = query.toLowerCase(Locale.ROOT);
        List<MemoryHitDTO> hits = new ArrayList<>();
        for (KeyAggregate key : keyRepository.listForSnapshot()) {
            if (key == null) {
                continue;
            }
            String sourceText = translationValue(key, srcLocale);
            if (sourceText == null) {
                continue;
            }
            String lower = sourceText.toLowerCase(Locale.ROOT);
            int score = lower.equals(needle) ? 100 : lower.contains(needle) ? 60
                    : (!needle.trim().isEmpty() && needle.contains(lower)) ? 50 : 0;
            if (score <= 0) {
                continue;
            }
            hits.add(MemoryHitDTO.builder()
                    .fullKey(key.getFullKey())
                    .namespace(key.getNamespace())
                    .sourceLocale(srcLocale)
                    .targetLocale(dstLocale)
                    .sourceText(sourceText)
                    .targetText(translationValue(key, dstLocale))
                    .score(score)
                    .build());
        }
        hits.sort(Comparator.comparingInt(MemoryHitDTO::getScore).reversed()
                .thenComparing(MemoryHitDTO::getFullKey));
        return hits.size() > safeLimit ? new ArrayList<>(hits.subList(0, safeLimit)) : hits;
    }

    @Override
    public MachineTranslateResultDTO translateByMt(MachineTranslateRequestDTO request) {
        if (request == null || request.getTexts() == null || request.getTexts().isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "texts is required");
        }
        if (request.getTexts().size() > MAX_MT_TEXTS) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "单次机翻最多 " + MAX_MT_TEXTS + " 条");
        }
        for (String text : request.getTexts()) {
            if (text == null || text.length() > 2000) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "单条文本不能为空且不超过 2000 字");
            }
        }
        String src = request.getSourceLocale() == null || request.getSourceLocale().isBlank()
                ? "zh-CN" : request.getSourceLocale().trim();
        String dst = request.getTargetLocale() == null || request.getTargetLocale().isBlank()
                ? "en-US" : request.getTargetLocale().trim();
        List<String> translations = machineTranslationPort.translate(src, dst, request.getTexts());
        return MachineTranslateResultDTO.builder()
                .sourceLocale(src)
                .targetLocale(dst)
                .translations(new ArrayList<>(translations))
                .reviewRequired(true)
                .note("机翻结果仅供译员参考，需人工审校并保存译文后才能发布")
                .build();
    }

    @Override
    public List<ReviewTaskDTO> listReviewTasks(String status, String assignee, int limit) {
        int safeLimit = Math.max(1, Math.min(limit <= 0 ? 100 : limit, 500));
        return reviewTaskRepository.list(trimToNull(status), trimToNull(assignee), safeLimit).stream()
                .map(this::toTaskDTO).toList();
    }

    @Override
    public ReviewTaskDTO createReviewTask(ReviewTaskSaveRequestDTO request, String operator) {
        if (request == null || request.getAssignee() == null || request.getAssignee().isBlank()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "assignee 必填");
        }
        String namespace = request.getNamespace() == null ? "" : request.getNamespace().trim();
        String locale = request.getLocale() == null ? "" : request.getLocale().trim();
        if (namespace.isEmpty() || locale.isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "namespace 与 locale 必填");
        }
        List<Long> keyIds = normalizeKeyIds(request.getKeyIds());
        if (keyIds.isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "请至少勾选一条待审校译文");
        }
        String title = request.getTitle() == null ? "" : request.getTitle().trim();
        if (title.isEmpty()) {
            title = namespace + " / " + locale + " 审校任务";
        }
        String op = operator == null || operator.isBlank() ? "admin" : operator.trim();
        LocalDateTime now = LocalDateTime.now();
        ReviewTaskEntity entity = ReviewTaskEntity.builder()
                .title(title)
                .namespace(namespace)
                .locale(locale)
                .assignee(request.getAssignee().trim())
                .status(PENDING)
                .dueDate(request.getDueDate())
                .note(request.getNote() == null ? "" : request.getNote())
                .keyIds(keyIds.stream().map(String::valueOf).collect(Collectors.joining(",")))
                .createdBy(op)
                .createTime(now)
                .updatedBy(op)
                .updateTime(now)
                .build();
        long id = reviewTaskRepository.save(entity);
        entity.setId(id);
        String dueText = entity.getDueDate() == null ? "未设置截止时间" : entity.getDueDate().format(DUE_FMT);
        sendMessage(entity.getAssignee(), "新的审校任务：" + title,
                "您有 " + keyIds.size() + " 条「" + namespace + " / " + locale + "」译文需要审校，请于 " + dueText + " 前完成。",
                MSG_TASK_ASSIGN, BIZ_REVIEW_TASK, id, now);
        return toTaskDTO(entity);
    }

    @Override
    public ReviewTaskDTO completeReviewTask(Long id, String operator) {
        return changeTaskStatus(id, DONE, operator);
    }

    @Override
    public ReviewTaskDTO cancelReviewTask(Long id, String operator) {
        return changeTaskStatus(id, CANCELLED, operator);
    }

    private ReviewTaskDTO changeTaskStatus(Long id, String target, String operator) {
        if (id == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "id is required");
        }
        ReviewTaskEntity entity = reviewTaskRepository.findById(id)
                .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND, "review task not found: " + id));
        if (!PENDING.equals(entity.getStatus())) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED,
                    "只有 PENDING 状态任务可变更，当前：" + entity.getStatus());
        }
        if (DONE.equals(target)) {
            List<Long> keyIds = parseKeyIds(entity.getKeyIds());
            if (!keyIds.isEmpty()) {
                int reviewed = 0;
                for (Long keyId : keyIds) {
                    Optional<KeyAggregate> keyOpt = keyRepository.findById(keyId);
                    if (keyOpt.isPresent() && isReviewed(keyOpt.get(), entity.getLocale())) {
                        reviewed++;
                    }
                }
                if (reviewed < keyIds.size()) {
                    throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED,
                            "还有 " + (keyIds.size() - reviewed) + " 条关联译文未审校，全部审校后才能完成任务");
                }
            }
        }
        entity.setStatus(target);
        entity.setUpdatedBy(operator == null || operator.isBlank() ? "admin" : operator.trim());
        entity.setUpdateTime(LocalDateTime.now());
        reviewTaskRepository.update(entity);
        // 完成或取消后停止提醒，并把该任务相关未读消息标记为已读
        userMessageRepository.markReadByBiz(BIZ_REVIEW_TASK, id);
        return toTaskDTO(entity);
    }

    @Override
    public ReviewTaskStatsDTO reviewTaskStats() {
        List<ReviewTaskEntity> tasks = reviewTaskRepository.list(null, null, 500);
        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatus.put(PENDING, 0L);
        byStatus.put(DONE, 0L);
        byStatus.put(CANCELLED, 0L);
        Map<String, Long> byAssignee = new LinkedHashMap<>();
        Map<String, Long> pendingByAssignee = new LinkedHashMap<>();
        for (ReviewTaskEntity t : tasks) {
            byStatus.merge(t.getStatus() == null ? "UNKNOWN" : t.getStatus(), 1L, Long::sum);
            String assignee = t.getAssignee() == null || t.getAssignee().isBlank() ? "-" : t.getAssignee();
            byAssignee.merge(assignee, 1L, Long::sum);
            if (PENDING.equals(t.getStatus())) {
                pendingByAssignee.merge(assignee, 1L, Long::sum);
            }
        }
        return ReviewTaskStatsDTO.builder()
                .total(tasks.size())
                .byStatus(byStatus)
                .byAssignee(byAssignee)
                .pendingByAssignee(pendingByAssignee)
                .build();
    }

    private static String translationValue(KeyAggregate key, String locale) {
        if (key.getTranslations() == null) {
            return null;
        }
        for (TranslationEntity t : key.getTranslations()) {
            if (locale.equals(t.getLocale()) && (t.getChannel() == null || t.getChannel().isBlank())
                    && (t.getTenant() == null || t.getTenant().isBlank())) {
                return t.getValue();
            }
        }
        return null;
    }

    @Override
    public List<UserMessageDTO> listMessages(String userName, boolean unreadOnly, int limit) {
        String user = requireUser(userName);
        int safeLimit = Math.max(1, Math.min(limit <= 0 ? 20 : limit, 100));
        return userMessageRepository.list(user, unreadOnly, safeLimit).stream().map(this::toMessageDTO).toList();
    }

    @Override
    public long countUnreadMessages(String userName) {
        return userMessageRepository.countUnread(requireUser(userName));
    }

    @Override
    public int markMessageRead(Long id, String userName) {
        if (id == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "id is required");
        }
        return userMessageRepository.markRead(id, requireUser(userName));
    }

    @Override
    public int markAllMessagesRead(String userName) {
        return userMessageRepository.markAllRead(requireUser(userName));
    }

    @Override
    public int sendReviewTaskReminders() {
        List<ReviewTaskEntity> tasks = reviewTaskRepository.list(PENDING, null, 500);
        if (tasks.isEmpty()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        int count = 0;
        for (ReviewTaskEntity task : tasks) {
            if (task.getAssignee() == null || task.getAssignee().isBlank()) {
                continue;
            }
            List<Long> keyIds = parseKeyIds(task.getKeyIds());
            int total = keyIds.size();
            int reviewed = 0;
            for (Long keyId : keyIds) {
                Optional<KeyAggregate> keyOpt = keyRepository.findById(keyId);
                if (keyOpt.isPresent() && isReviewed(keyOpt.get(), task.getLocale())) {
                    reviewed++;
                }
            }
            // 最近一条消息（分配或上一次提醒）距今不足提醒间隔时跳过
            Optional<UserMessageEntity> latest = userMessageRepository.findLatestByBiz(
                    task.getAssignee(), BIZ_REVIEW_TASK, task.getId());
            if (latest.isPresent()) {
                LocalDateTime last = latest.get().getUpdateTime() != null
                        ? latest.get().getUpdateTime() : latest.get().getCreateTime();
                if (last != null && last.isAfter(now.minusMinutes(Math.max(0, remindIntervalMinutes)))) {
                    continue;
                }
            }
            String dueText = task.getDueDate() == null ? "未设置截止时间" : task.getDueDate().format(DUE_FMT);
            boolean overdue = task.getDueDate() != null && task.getDueDate().isBefore(now);
            String title;
            String content;
            if (total > 0 && reviewed >= total) {
                title = "审校任务待确认：" + task.getTitle();
                content = "「" + task.getNamespace() + " / " + task.getLocale() + "」关联的 " + total
                        + " 条译文已全部审校，请确认完成任务；截止时间：" + dueText + "。";
            } else {
                String remain = total > 0
                        ? "已审校 " + reviewed + " / " + total + " 条，还有 " + (total - reviewed) + " 条待审校"
                        : "任务尚未完成";
                title = (overdue ? "审校任务已超期：" : "审校任务提醒：") + task.getTitle();
                content = "「" + task.getNamespace() + " / " + task.getLocale() + "」" + remain
                        + "；截止时间：" + dueText + (overdue ? "（已超期）" : "") + "。";
            }
            Optional<UserMessageEntity> unread = userMessageRepository.findUnreadReminder(
                    task.getAssignee(), BIZ_REVIEW_TASK, task.getId(), MSG_TASK_REMIND);
            if (unread.isPresent()) {
                UserMessageEntity m = unread.get();
                m.setTitle(title);
                m.setContent(content);
                m.setUpdateTime(now);
                userMessageRepository.update(m);
            } else {
                sendMessage(task.getAssignee(), title, content, MSG_TASK_REMIND, BIZ_REVIEW_TASK, task.getId(), now);
            }
            count++;
        }
        return count;
    }

    private void sendMessage(String userName, String title, String content, String msgType,
                             String bizType, Long bizId, LocalDateTime now) {
        userMessageRepository.save(UserMessageEntity.builder()
                .userName(userName)
                .title(title)
                .content(content == null ? "" : content)
                .msgType(msgType)
                .bizType(bizType)
                .bizId(bizId)
                .readFlag(0)
                .createTime(now)
                .updateTime(now)
                .build());
    }

    private static String requireUser(String userName) {
        if (userName == null || userName.isBlank()) {
            throw new AppException(ResponseCode.UNAUTHORIZED, "未登录用户无法查看站内消息");
        }
        return userName.trim();
    }

    private UserMessageDTO toMessageDTO(UserMessageEntity e) {
        return UserMessageDTO.builder()
                .id(e.getId()).userName(e.getUserName()).title(e.getTitle()).content(e.getContent())
                .msgType(e.getMsgType()).bizType(e.getBizType()).bizId(e.getBizId())
                .read(e.getReadFlag() != null && e.getReadFlag() == 1)
                .createTime(e.getCreateTime()).updateTime(e.getUpdateTime()).build();
    }

    private GlossaryTermDTO toGlossaryDTO(GlossaryTermEntity e) {
        return GlossaryTermDTO.builder()
                .id(e.getId()).namespace(e.getNamespace()).sourceTerm(e.getSourceTerm())
                .locale(e.getLocale()).targetTerm(e.getTargetTerm())
                .preferred(e.getPreferred() == null || e.getPreferred())
                .description(e.getDescription()).createdBy(e.getCreatedBy())
                .updatedBy(e.getUpdatedBy()).updateTime(e.getUpdateTime()).build();
    }

    private ReviewTaskDTO toTaskDTO(ReviewTaskEntity e) {
        List<Long> keyIds = parseKeyIds(e.getKeyIds());
        List<String> keyFullKeys = new ArrayList<>();
        int reviewedCount = 0;
        for (Long keyId : keyIds) {
            Optional<KeyAggregate> keyOpt = keyRepository.findById(keyId);
            if (keyOpt.isEmpty()) {
                continue;
            }
            KeyAggregate key = keyOpt.get();
            keyFullKeys.add(key.getFullKey());
            if (isReviewed(key, e.getLocale())) {
                reviewedCount++;
            }
        }
        return ReviewTaskDTO.builder()
                .id(e.getId()).title(e.getTitle()).namespace(e.getNamespace()).locale(e.getLocale())
                .assignee(e.getAssignee()).status(e.getStatus()).dueDate(e.getDueDate()).note(e.getNote())
                .keyIds(keyIds).keyFullKeys(keyFullKeys)
                .totalCount(keyIds.size()).reviewedCount(reviewedCount)
                .createdBy(e.getCreatedBy()).createTime(e.getCreateTime())
                .updatedBy(e.getUpdatedBy()).updateTime(e.getUpdateTime()).build();
    }

    private static boolean isReviewed(KeyAggregate key, String locale) {
        if (key.getTranslations() == null) {
            return false;
        }
        for (TranslationEntity t : key.getTranslations()) {
            if (locale.equals(t.getLocale()) && (t.getChannel() == null || t.getChannel().isBlank())
                    && (t.getTenant() == null || t.getTenant().isBlank())) {
                return TranslationStatusEnumVO.REVIEWED.equals(t.getStatus());
            }
        }
        return false;
    }

    private static List<Long> normalizeKeyIds(List<Long> keyIds) {
        if (keyIds == null) {
            return new ArrayList<>();
        }
        Set<Long> distinct = new LinkedHashSet<>();
        for (Long id : keyIds) {
            if (id != null) {
                distinct.add(id);
            }
        }
        return new ArrayList<>(distinct);
    }

    private static List<Long> parseKeyIds(String raw) {
        List<Long> result = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return result;
        }
        for (String part : raw.split(",")) {
            String s = part.trim();
            if (s.isEmpty()) {
                continue;
            }
            try {
                result.add(Long.parseLong(s));
            } catch (NumberFormatException ignored) {
                // 忽略脏数据
            }
        }
        return result;
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
