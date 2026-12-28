package vip.changpeng.myi18n.console.web.dashboard;

import java.time.LocalDateTime;
import java.util.List;

/** 首页指标概览 */
public record DashboardOverviewDTO(String scope, LocalDateTime generatedAt, List<Group> groups) {

    /** 指标分组 */
    public record Group(String key, String title, List<Card> cards) {
    }

    /** 指标卡片 */
    public record Card(String code, String name, String value, String unit, String statusLabel, String statusType,
                       String trendDirection, String trendTone, String trendText, String description,
                       LocalDateTime updatedAt) {
    }
}
