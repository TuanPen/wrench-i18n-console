package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 规则返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleResponseDTO {

    private Long id;
    private String scope;
    private Integer priority;
    private Boolean enabled;
    private String name;
    private RuleConditionDTO condition;
    private RuleActionDTO action;
    private String remark;
    private java.time.LocalDateTime updateTime;
}
