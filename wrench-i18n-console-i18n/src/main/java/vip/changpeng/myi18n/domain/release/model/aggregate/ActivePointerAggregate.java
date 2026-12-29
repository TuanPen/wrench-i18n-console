package vip.changpeng.myi18n.domain.release.model.aggregate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 生效指针：activeVersion 指向当前快照；emergencyDisabled 为应急总闸。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivePointerAggregate {

    private String scope;
    private Long activeVersion;
    private Long previousVersion;
    private Boolean emergencyDisabled;
    /** 应急总闸原因 */
    private String emergencyReason;
    /** 应急总闸计划自动恢复时间 */
    private LocalDateTime emergencyUntil;
    private Integer rowVersion;
    private String updatedBy;
    private LocalDateTime updateTime;
}
