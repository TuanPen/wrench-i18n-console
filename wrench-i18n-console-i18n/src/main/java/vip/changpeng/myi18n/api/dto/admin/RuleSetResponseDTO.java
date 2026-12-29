package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 规则集返回 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleSetResponseDTO {

    private String scope;
    private List<RuleResponseDTO> rules;
}
