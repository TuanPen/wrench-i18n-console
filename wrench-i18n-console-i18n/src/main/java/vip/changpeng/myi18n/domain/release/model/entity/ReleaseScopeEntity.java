package vip.changpeng.myi18n.domain.release.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 发布作用域（品牌/租户/环境），各自维护独立的生效指针与版本 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseScopeEntity {
    private String scope;
    private String name;
    private String description;
    private String defaultLocale;
    private Boolean enabled;
    private String createdBy;
    private LocalDateTime createTime;
    private String updatedBy;
    private LocalDateTime updateTime;
}
