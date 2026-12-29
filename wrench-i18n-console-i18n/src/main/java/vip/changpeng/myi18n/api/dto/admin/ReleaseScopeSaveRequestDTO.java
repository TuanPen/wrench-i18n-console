package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 保存发布作用域请求 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseScopeSaveRequestDTO {
    private String scope;
    private String name;
    private String description;
    private String defaultLocale;
    private Boolean enabled;
}
