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
public class MappingSetPO {
    /** 映射集标识 */
    private String id;
    /** 所属命名空间 */
    private String namespace;
    /** 匹配方式：0=按字段选择器作用，1=整值匹配 */
    private Integer matchWholeValue;
    /** 是否启用：1=启用，0=停用 */
    private Integer enabled;
    /** 说明 */
    private String description;
    /** 乐观锁版本号 */
    private Integer rowVersion;
    /** 最后修改人 */
    private String updatedBy;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
