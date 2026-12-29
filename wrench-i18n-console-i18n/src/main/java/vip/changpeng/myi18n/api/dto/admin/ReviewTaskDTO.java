package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** 审校任务 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewTaskDTO {
    private Long id;
    private String title;
    private String namespace;
    private String locale;
    private String assignee;
    private String status;
    private LocalDateTime dueDate;
    private String note;
    private String createdBy;
    private LocalDateTime createTime;
    private String updatedBy;
    private LocalDateTime updateTime;
    /** 关联待审校的词条 ID 列表 */
    private List<Long> keyIds;
    /** 关联待审校的词条完整 Key（用于展示） */
    private List<String> keyFullKeys;
    /** 关联词条总数 */
    private Integer totalCount;
    /** 其中当前语言已审校的条数 */
    private Integer reviewedCount;
}
