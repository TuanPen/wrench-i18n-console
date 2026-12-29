package vip.changpeng.myi18n.cases.policy;

import vip.changpeng.myi18n.api.dto.admin.RuleSetResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleSetSaveRequestDTO;

public interface IRuleCase {

    RuleSetResponseDTO load(String scope);

    RuleSetResponseDTO save(RuleSetSaveRequestDTO request, String operator);
}
