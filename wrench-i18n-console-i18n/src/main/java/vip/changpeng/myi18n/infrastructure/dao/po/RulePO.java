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
public class RulePO {
    /** 主键 */
    private Long id;
    /** 作用域，默认 default */
    private String scope;
    /** 优先级，升序，先命中先生效 */
    private Integer priority;
    /** 是否启用：1=启用，0=停用 */
    private Integer enabled;
    /** 规则名 */
    private String name;
    /** 匹配条件 JSON */
    private String conditionJson;
    /** 动作配置 JSON */
    private String actionJson;
    /** 备注 */
    private String remark;
    /** 乐观锁版本号 */
    private Integer rowVersion;
    /** 最后修改人 */
    private String updatedBy;
    /** 创建时间 */
    private LocalDateTime createTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
