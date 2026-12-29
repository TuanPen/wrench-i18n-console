package vip.changpeng.myi18n.api.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** 规则集保存请求（整表顺序即优先级） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleSetSaveRequestDTO {

    private String scope;
    private List<RuleDTO> rules;
}
