package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

/** 审校任务统计 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewTaskStatsDTO {
    private long total;
    @Builder.Default
    private Map<String, Long> byStatus = new LinkedHashMap<>();
    @Builder.Default
    private Map<String, Long> byAssignee = new LinkedHashMap<>();
    @Builder.Default
    private Map<String, Long> pendingByAssignee = new LinkedHashMap<>();
}
