package vip.changpeng.myi18n.console.web.dashboard;

import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.api.dto.admin.KeyResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.MissingKeyStatDTO;
import vip.changpeng.myi18n.api.dto.admin.PointerResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseApprovalResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskDTO;
import vip.changpeng.myi18n.api.dto.admin.ReviewTaskStatsDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationResponseDTO;
import vip.changpeng.myi18n.cases.catalog.IKeyCase;
import vip.changpeng.myi18n.cases.collab.ICollabCase;
import vip.changpeng.myi18n.cases.release.IMissingKeyStatCase;
import vip.changpeng.myi18n.cases.release.IReleaseCase;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * 首页指标聚合：复用控制面用例统计系统状态、问题处理、处理效果，并实时探测数据面性能指标。
 */
@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);
    private static final String DEFAULT_SCOPE = "default";
    private static final int TREND_DAYS = 7;
    private static final int MISSING_LIMIT = 2000;
    private static final int TASK_LIMIT = 500;
    private static final int APPROVAL_LIMIT = 200;
    private static final int MAX_ERROR_TEXT = 80;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Resource
    private IKeyCase keyCase;
    @Resource
    private IReleaseCase releaseCase;
    @Resource
    private IMissingKeyStatCase missingKeyStatCase;
    @Resource
    private ICollabCase collabCase;
    @Resource
    private SidecarProbe sidecarProbe;

    private final AtomicReference<String> lastSystemState = new AtomicReference<>();

    public DashboardOverviewDTO overview(String scope) {
        String targetScope = scope == null || scope.isBlank() ? DEFAULT_SCOPE : scope.trim();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime recentStart = now.minusDays(TREND_DAYS);
        LocalDateTime prevStart = now.minusDays(TREND_DAYS * 2L);

        PointerResponseDTO pointer = safe(() -> releaseCase.pointer(targetScope), null);
        List<ReleaseResponseDTO> releases = orEmpty(safe(() -> releaseCase.list(targetScope), List.of()));
        List<KeyResponseDTO> keys = orEmpty(safe(() -> keyCase.list(null), List.of()));
        List<MissingKeyStatDTO> missing = orEmpty(safe(() -> missingKeyStatCase.list(null, MISSING_LIMIT), List.of()));
        ReviewTaskStatsDTO taskStats = safe(collabCase::reviewTaskStats, null);
        List<ReviewTaskDTO> tasks = orEmpty(safe(() -> collabCase.listReviewTasks(null, null, TASK_LIMIT), List.of()));
        List<ReleaseApprovalResponseDTO> approvals = orEmpty(
                safe(() -> releaseCase.listApprovals(targetScope, APPROVAL_LIMIT), List.of()));
        SidecarProbe.ProbeResult probe = sidecarProbe.probe();

        TranslationStats translationStats = countTranslations(keys, recentStart, prevStart);
        MissingStats missingStats = countMissing(missing, recentStart, prevStart);
        TaskStats taskCounts = countTasks(taskStats, tasks, recentStart, prevStart);
        ApprovalStats approvalCounts = countApprovals(approvals, recentStart, prevStart);

        List<DashboardOverviewDTO.Group> groups = List.of(
                new DashboardOverviewDTO.Group("system", "系统状态", List.of(
                        systemStatusCard(pointer, probe, targetScope, now),
                        activeVersionCard(pointer, releases, now))),
                new DashboardOverviewDTO.Group("issue", "问题处理情况", List.of(
                        pendingIssueCard(translationStats, missingStats, taskCounts, approvalCounts, now),
                        handledIssueCard(translationStats, taskCounts, approvalCounts, now))),
                new DashboardOverviewDTO.Group("effect", "处理效果", List.of(
                        coverageCard(translationStats, now),
                        taskCompletionCard(taskCounts, now))),
                new DashboardOverviewDTO.Group("performance", "性能指标", List.of(
                        latencyCard(probe),
                        shardCard(probe))));

        return new DashboardOverviewDTO(targetScope, now, groups);
    }

    private DashboardOverviewDTO.Card systemStatusCard(PointerResponseDTO pointer, SidecarProbe.ProbeResult probe,
                                                       String scope, LocalDateTime now) {
        boolean emergency = pointer != null && Boolean.TRUE.equals(pointer.getEmergencyDisabled());
        String state;
        String statusType;
        String description;
        if (emergency) {
            state = "应急中";
            statusType = "danger";
            description = "应急总闸开启：响应统一按默认语言渲染";
        } else if (!probe.ok()) {
            state = "降级";
            statusType = "warning";
            description = "数据面不可达，网关将原样透传上游响应";
        } else if (!probe.ready()) {
            state = "同步中";
            statusType = "warning";
            description = "数据面已连通，快照尚未就绪";
        } else {
            state = "正常";
            statusType = "success";
            description = "数据面就绪 · 作用域 " + scope + " · 版本 v" + probe.version();
        }
        String previousState = lastSystemState.getAndSet(state);
        String trendText;
        String trendDirection;
        String trendTone;
        if (previousState == null) {
            trendText = "首次检查";
            trendDirection = "flat";
            trendTone = "neutral";
        } else if (previousState.equals(state)) {
            trendText = "较上次检查 持平";
            trendDirection = "flat";
            trendTone = "neutral";
        } else {
            trendText = "较上次检查：" + previousState + " → " + state;
            boolean improved = "正常".equals(state);
            trendDirection = improved ? "up" : "down";
            trendTone = improved ? "positive" : ("应急中".equals(state) ? "negative" : "neutral");
        }
        return card("system-status", "系统运行状态", state, "", state, statusType,
                trendDirection, trendTone, trendText, description,
                probe.at() != null ? probe.at() : now);
    }

    private DashboardOverviewDTO.Card activeVersionCard(PointerResponseDTO pointer, List<ReleaseResponseDTO> releases,
                                                       LocalDateTime now) {
        Long activeVersion = pointer == null ? null : pointer.getActiveVersion();
        Long previousVersion = pointer == null ? null : pointer.getPreviousVersion();
        ReleaseResponseDTO activeRelease = null;
        ReleaseResponseDTO previousRelease = null;
        ReleaseResponseDTO latestRelease = null;
        for (ReleaseResponseDTO release : releases) {
            if (release == null || release.getVersion() == null) {
                continue;
            }
            if (latestRelease == null || release.getVersion() > latestRelease.getVersion()) {
                latestRelease = release;
            }
            if (activeVersion != null && release.getVersion().equals(activeVersion)) {
                activeRelease = release;
            }
            if (previousVersion != null && release.getVersion().equals(previousVersion)) {
                previousRelease = release;
            }
        }
        if (previousRelease == null && activeRelease != null) {
            for (ReleaseResponseDTO release : releases) {
                if (release == null || release.getVersion() == null
                        || release.getVersion() >= activeRelease.getVersion()) {
                    continue;
                }
                if (previousRelease == null || release.getVersion() > previousRelease.getVersion()) {
                    previousRelease = release;
                }
            }
        }
        boolean published = activeVersion != null && activeVersion > 0;
        String description = latestRelease == null
                ? "暂无发布记录"
                : "最新发布 v" + latestRelease.getVersion() + " · 词条 " + keyCount(latestRelease)
                        + " · 分片 " + shardCount(latestRelease);
        String trendText;
        String trendDirection = "flat";
        if (activeRelease != null && previousRelease != null) {
            long diff = keyCount(activeRelease) - keyCount(previousRelease);
            trendText = "较上一版 词条 " + (diff > 0 ? "+" : "") + diff;
            trendDirection = diff > 0 ? "up" : (diff < 0 ? "down" : "flat");
        } else if (activeRelease != null) {
            trendText = "首个发布版本";
        } else {
            trendText = published ? "发布记录加载中" : "尚未发布";
        }
        LocalDateTime updatedAt = activeRelease != null && activeRelease.getCreateTime() != null
                ? activeRelease.getCreateTime()
                : (pointer != null && pointer.getUpdateTime() != null ? pointer.getUpdateTime() : now);
        return card("active-version", "当前生效版本", published ? String.valueOf(activeVersion) : "--", "版本",
                published ? "生效中" : "未发布", published ? "success" : "info",
                trendDirection, "neutral", trendText, description, updatedAt);
    }

    private DashboardOverviewDTO.Card pendingIssueCard(TranslationStats ts, MissingStats ms, TaskStats tasks,
                                                       ApprovalStats approvals, LocalDateTime now) {
        long pending = ts.draft + ms.items + tasks.pending + approvals.pending;
        String statusLabel;
        String statusType;
        if (pending == 0) {
            statusLabel = "无待处理";
            statusType = "success";
        } else if (pending >= 10) {
            statusLabel = "积压";
            statusType = "danger";
        } else {
            statusLabel = "待处理";
            statusType = "warning";
        }
        String direction = compareDirection(ms.recent, ms.previous);
        String trendText = ms.items == 0
                ? "近 7 天无新增缺失"
                : "近 7 天新增缺失 " + ms.recent + " 项 · 前 7 天 " + ms.previous + " 项";
        String description = "译文待审校 " + ts.draft + " · 任务待处理 " + tasks.pending
                + " · 审批待处理 " + approvals.pending + " · 缺失词条 " + ms.items;
        return card("pending-issues", "待处理问题", String.valueOf(pending), "项",
                statusLabel, statusType, direction, toneOf(direction, false), trendText, description, now);
    }

    private DashboardOverviewDTO.Card handledIssueCard(TranslationStats ts, TaskStats tasks,
                                                       ApprovalStats approvals, LocalDateTime now) {
        long handled = ts.reviewed + tasks.done + approvals.approved;
        long recentHandled = ts.recentReviewed + tasks.recentDone + approvals.recentApproved;
        long previousHandled = ts.prevReviewed + tasks.prevDone + approvals.prevApproved;
        String direction = compareDirection(recentHandled, previousHandled);
        String description = "已审校译文 " + ts.reviewed + " · 完成任务 " + tasks.done
                + " · 通过审批 " + approvals.approved;
        return card("handled-issues", "已处理问题", String.valueOf(handled), "项",
                handled > 0 ? "已处理" : "暂无处理", handled > 0 ? "success" : "info",
                direction, toneOf(direction, true),
                "近 7 天处理 " + recentHandled + " 项 · 前 7 天 " + previousHandled + " 项",
                description, now);
    }

    private DashboardOverviewDTO.Card coverageCard(TranslationStats ts, LocalDateTime now) {
        double rate = ts.total > 0 ? ts.reviewed * 100.0 / ts.total : 0;
        String value = ts.total > 0 ? String.format(Locale.ROOT, "%.1f", rate) : "--";
        String statusLabel;
        String statusType;
        if (ts.total == 0) {
            statusLabel = "暂无译文";
            statusType = "info";
        } else if (rate >= 90) {
            statusLabel = "已达标";
            statusType = "success";
        } else if (rate >= 60) {
            statusLabel = "待提升";
            statusType = "warning";
        } else {
            statusLabel = "偏低";
            statusType = "danger";
        }
        String direction = compareDirection(ts.recentReviewed, ts.prevReviewed);
        String description = "已审校 " + ts.reviewed + " 条 / 共 " + ts.total + " 条译文";
        return card("review-coverage", "译文审校覆盖率", value, "%", statusLabel, statusType,
                direction, toneOf(direction, true),
                "近 7 天审校 " + ts.recentReviewed + " 条 · 前 7 天 " + ts.prevReviewed + " 条",
                description, now);
    }

    private DashboardOverviewDTO.Card taskCompletionCard(TaskStats tasks, LocalDateTime now) {
        long effective = Math.max(0, tasks.total - tasks.cancelled);
        double rate = effective > 0 ? tasks.done * 100.0 / effective : 0;
        String value = effective > 0 ? String.format(Locale.ROOT, "%.1f", rate) : "--";
        String statusLabel;
        String statusType;
        if (effective == 0) {
            statusLabel = "暂无任务";
            statusType = "info";
        } else if (rate >= 90) {
            statusLabel = "完成良好";
            statusType = "success";
        } else if (rate >= 60) {
            statusLabel = "推进中";
            statusType = "warning";
        } else {
            statusLabel = "滞后";
            statusType = "danger";
        }
        String direction = compareDirection(tasks.recentDone, tasks.prevDone);
        String description = "已完成 " + tasks.done + " / 有效任务 " + effective
                + (tasks.cancelled > 0 ? "（已取消 " + tasks.cancelled + "）" : "");
        return card("task-completion", "审校任务完成率", value, "%", statusLabel, statusType,
                direction, toneOf(direction, true),
                "近 7 天完成 " + tasks.recentDone + " 项 · 前 7 天 " + tasks.prevDone + " 项",
                description, now);
    }

    private DashboardOverviewDTO.Card latencyCard(SidecarProbe.ProbeResult probe) {
        String value = probe.ok() ? String.valueOf(probe.latencyMs()) : "--";
        String statusLabel;
        String statusType;
        if (!probe.ok()) {
            statusLabel = "不可达";
            statusType = "danger";
        } else if (probe.latencyMs() <= 100) {
            statusLabel = "流畅";
            statusType = "success";
        } else if (probe.latencyMs() <= 300) {
            statusLabel = "偏高";
            statusType = "warning";
        } else {
            statusLabel = "缓慢";
            statusType = "danger";
        }
        String description;
        if (probe.ok()) {
            description = "GET /inner/v1/status 实时探测 · 近 5 次均值 "
                    + (probe.avgLatencyMs() == null ? "--" : probe.avgLatencyMs() + " ms");
        } else {
            description = "探测失败：" + truncate(probe.lastError(), MAX_ERROR_TEXT);
        }
        String trendText;
        String trendDirection;
        String trendTone;
        if (probe.previousLatencyMs() == null) {
            trendText = "首次采样";
            trendDirection = "flat";
            trendTone = "neutral";
        } else {
            long diff = probe.latencyMs() - probe.previousLatencyMs();
            trendText = "较上次 " + (diff > 0 ? "+" : "") + diff + " ms";
            trendDirection = diff > 0 ? "up" : (diff < 0 ? "down" : "flat");
            // 毫秒级抖动不超过 max(5ms, 上次的 10%) 时按中性处理，避免频繁变红
            boolean meaningful = Math.abs(diff) > Math.max(5, probe.previousLatencyMs() / 10);
            trendTone = !meaningful ? "neutral" : (diff > 0 ? "negative" : "positive");
        }
        return card("sidecar-latency", "数据面响应延迟", value, "ms", statusLabel, statusType,
                trendDirection, trendTone, trendText, description, probe.at());
    }

    private DashboardOverviewDTO.Card shardCard(SidecarProbe.ProbeResult probe) {
        String value = probe.ok() ? String.valueOf(probe.loadedShardCount()) : "--";
        String statusLabel;
        String statusType;
        if (!probe.ok()) {
            statusLabel = "不可达";
            statusType = "danger";
        } else if (probe.ready()) {
            statusLabel = "已就绪";
            statusType = "success";
        } else {
            statusLabel = "加载中";
            statusType = "warning";
        }
        String description;
        if (probe.ok()) {
            description = "已加载 " + probe.loadedShardCount() + " / 共 " + probe.shardCount() + " 片（按需加载）"
                    + (probe.lastRefreshAt() != null ? " · 上次刷新 " + TIME_FORMAT.format(probe.lastRefreshAt()) : "");
        } else {
            description = "无法读取数据面快照状态";
        }
        String trendText;
        String trendDirection = "flat";
        if (probe.previousLoadedShardCount() == null) {
            trendText = "首次采样";
        } else {
            int diff = probe.loadedShardCount() - probe.previousLoadedShardCount();
            trendText = "较上次 " + (diff > 0 ? "+" : "") + diff + " 片";
            trendDirection = diff > 0 ? "up" : (diff < 0 ? "down" : "flat");
        }
        return card("shard-loaded", "快照分片加载", value, "片", statusLabel, statusType,
                trendDirection, "neutral", trendText, description,
                probe.lastRefreshAt() != null ? probe.lastRefreshAt() : probe.at());
    }

    private TranslationStats countTranslations(List<KeyResponseDTO> keys, LocalDateTime recentStart,
                                               LocalDateTime prevStart) {
        TranslationStats stats = new TranslationStats();
        for (KeyResponseDTO key : keys) {
            if (key == null || key.getTranslations() == null || "DEPRECATED".equalsIgnoreCase(key.getLifecycle())) {
                continue;
            }
            for (TranslationResponseDTO translation : key.getTranslations()) {
                if (translation == null) {
                    continue;
                }
                stats.total++;
                if ("REVIEWED".equalsIgnoreCase(translation.getStatus())) {
                    stats.reviewed++;
                    LocalDateTime at = translation.getUpdateTime();
                    if (inRecent(at, recentStart)) {
                        stats.recentReviewed++;
                    } else if (inPrevious(at, recentStart, prevStart)) {
                        stats.prevReviewed++;
                    }
                } else {
                    stats.draft++;
                }
            }
        }
        return stats;
    }

    private MissingStats countMissing(List<MissingKeyStatDTO> missing, LocalDateTime recentStart,
                                      LocalDateTime prevStart) {
        MissingStats stats = new MissingStats();
        stats.items = missing.size();
        for (MissingKeyStatDTO item : missing) {
            LocalDateTime at = item == null ? null : item.getFirstSeen();
            if (inRecent(at, recentStart)) {
                stats.recent++;
            } else if (inPrevious(at, recentStart, prevStart)) {
                stats.previous++;
            }
        }
        return stats;
    }

    private TaskStats countTasks(ReviewTaskStatsDTO taskStats, List<ReviewTaskDTO> tasks, LocalDateTime recentStart,
                                 LocalDateTime prevStart) {
        TaskStats stats = new TaskStats();
        if (taskStats != null && taskStats.getByStatus() != null && !taskStats.getByStatus().isEmpty()) {
            Map<String, Long> byStatus = taskStats.getByStatus();
            stats.pending = byStatus.getOrDefault("PENDING", 0L);
            stats.done = byStatus.getOrDefault("DONE", 0L);
            stats.cancelled = byStatus.getOrDefault("CANCELLED", 0L);
            stats.total = taskStats.getTotal() > 0
                    ? taskStats.getTotal()
                    : byStatus.values().stream().filter(v -> v != null).mapToLong(Long::longValue).sum();
        } else {
            for (ReviewTaskDTO task : tasks) {
                if (task == null || task.getStatus() == null) {
                    continue;
                }
                stats.total++;
                switch (task.getStatus().toUpperCase(Locale.ROOT)) {
                    case "PENDING" -> stats.pending++;
                    case "DONE" -> stats.done++;
                    case "CANCELLED" -> stats.cancelled++;
                    default -> {
                    }
                }
            }
        }
        for (ReviewTaskDTO task : tasks) {
            if (task == null || !"DONE".equalsIgnoreCase(task.getStatus())) {
                continue;
            }
            LocalDateTime at = task.getUpdateTime();
            if (inRecent(at, recentStart)) {
                stats.recentDone++;
            } else if (inPrevious(at, recentStart, prevStart)) {
                stats.prevDone++;
            }
        }
        return stats;
    }

    private ApprovalStats countApprovals(List<ReleaseApprovalResponseDTO> approvals, LocalDateTime recentStart,
                                         LocalDateTime prevStart) {
        ApprovalStats stats = new ApprovalStats();
        for (ReleaseApprovalResponseDTO approval : approvals) {
            if (approval == null || approval.getStatus() == null) {
                continue;
            }
            String status = approval.getStatus().toUpperCase(Locale.ROOT);
            if ("PENDING".equals(status)) {
                stats.pending++;
            } else if ("APPROVED".equals(status) || "USED".equals(status)) {
                stats.approved++;
                LocalDateTime at = approval.getApprovedAt();
                if (inRecent(at, recentStart)) {
                    stats.recentApproved++;
                } else if (inPrevious(at, recentStart, prevStart)) {
                    stats.prevApproved++;
                }
            }
        }
        return stats;
    }

    private static DashboardOverviewDTO.Card card(String code, String name, String value, String unit,
                                                  String statusLabel, String statusType, String trendDirection,
                                                  String trendTone, String trendText, String description,
                                                  LocalDateTime updatedAt) {
        return new DashboardOverviewDTO.Card(code, name, value, unit, statusLabel, statusType,
                trendDirection, trendTone, trendText, description, updatedAt);
    }

    private static boolean inRecent(LocalDateTime at, LocalDateTime recentStart) {
        return at != null && !at.isBefore(recentStart);
    }

    private static boolean inPrevious(LocalDateTime at, LocalDateTime recentStart, LocalDateTime prevStart) {
        return at != null && !at.isBefore(prevStart) && at.isBefore(recentStart);
    }

    private static String compareDirection(long current, long previous) {
        return current > previous ? "up" : (current < previous ? "down" : "flat");
    }

    /** higherIsBetter=true 时上升为正向，否则上升为负向 */
    private static String toneOf(String direction, boolean higherIsBetter) {
        if ("flat".equals(direction)) {
            return "neutral";
        }
        boolean up = "up".equals(direction);
        return up == higherIsBetter ? "positive" : "negative";
    }

    private static long keyCount(ReleaseResponseDTO release) {
        return release.getKeyCount() == null ? 0L : release.getKeyCount();
    }

    private static long shardCount(ReleaseResponseDTO release) {
        return release.getShardCount() == null ? 0L : release.getShardCount();
    }

    private static String truncate(String text, int maxLength) {
        if (text == null || text.isBlank()) {
            return "数据面不可达";
        }
        String singleLine = text.replaceAll("\\s+", " ").trim();
        return singleLine.length() <= maxLength ? singleLine : singleLine.substring(0, maxLength) + "...";
    }

    private static <T> T safe(Supplier<T> supplier, T fallback) {
        try {
            return supplier.get();
        } catch (RuntimeException e) {
            log.warn("dashboard data source unavailable: {}", e.getMessage());
            return fallback;
        }
    }

    private static <T> List<T> orEmpty(List<T> list) {
        return list == null ? List.of() : list;
    }

    private static final class TranslationStats {
        private long total;
        private long reviewed;
        private long draft;
        private long recentReviewed;
        private long prevReviewed;
    }

    private static final class MissingStats {
        private long items;
        private long recent;
        private long previous;
    }

    private static final class TaskStats {
        private long total;
        private long pending;
        private long done;
        private long cancelled;
        private long recentDone;
        private long prevDone;
    }

    private static final class ApprovalStats {
        private long pending;
        private long approved;
        private long recentApproved;
        private long prevApproved;
    }
}
