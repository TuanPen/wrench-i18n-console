package vip.changpeng.myi18n.infrastructure.dao.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NamespacePO {
    /** 命名空间标识 */
    private String namespace;
    /** 所属渠道，如 web / app */
    private String appChannel;
    /** 缺词策略：DEFAULT_LOCALE / EMPTY / READABLE_KEY */
    private String missingPolicy;
    /** 是否允许字符串内嵌入标记 */
    private Integer embeddedMarkerEnabled;
    /** 说明 */
    private String description;
    /** 是否启用：1=启用，0=停用 */
    private Integer enabled;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
