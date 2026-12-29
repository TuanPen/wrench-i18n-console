package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 规则条件 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleConditionDTO {

    private List<String> routePatterns;
    private List<Integer> statusCodes;
    private List<String> contentTypes;
    private Integer minBodyBytes;
    private Integer maxBodyBytes;
    private List<String> tenants;
    private List<String> channels;
    private Integer grayPercent;
    private Boolean markerRequired;
}
