package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 发布作用域 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseScopeDTO {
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
