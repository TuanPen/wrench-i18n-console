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
public class ActivePointerPO {
    /** 作用域，默认 default */
    private String scope;
    /** 当前生效版本，0 表示尚无可用快照 */
    private Long activeVersion;
    /** 上一个生效版本，用于回滚 */
    private Long previousVersion;
    /** 应急总闸：1=数据面全部跳过转换 */
    private Integer emergencyDisabled;
    /** 应急总闸原因 */
    private String emergencyReason;
    /** 应急总闸计划自动恢复时间 */
    private LocalDateTime emergencyUntil;
    /** 乐观锁版本号 */
    private Integer rowVersion;
    /** 最后修改人 */
    private String updatedBy;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
