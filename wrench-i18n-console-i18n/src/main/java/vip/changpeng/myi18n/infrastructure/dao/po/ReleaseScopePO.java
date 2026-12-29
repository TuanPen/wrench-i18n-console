package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 发布作用域表 PO */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseScopePO {
    private String scope;
    private String name;
    private String description;
    private String defaultLocale;
    private Integer enabled;
    private String createdBy;
    private LocalDateTime createTime;
    private String updatedBy;
    private LocalDateTime updateTime;
}
