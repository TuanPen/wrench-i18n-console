package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 审校任务表 PO */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewTaskPO {
    private Long id;
    private String title;
    private String namespace;
    private String locale;
    private String assignee;
    private String status;
    private LocalDateTime dueDate;
    private String note;
    private String keyIds;
    private String createdBy;
    private LocalDateTime createTime;
    private String updatedBy;
    private LocalDateTime updateTime;
}
