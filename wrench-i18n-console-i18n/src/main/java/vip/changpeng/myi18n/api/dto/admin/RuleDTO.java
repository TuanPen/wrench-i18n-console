package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 规则入参 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleDTO {

    private Long id;
    private String name;
    private Boolean enabled;
    private RuleConditionDTO condition;
    private RuleActionDTO action;
    private String remark;
}
