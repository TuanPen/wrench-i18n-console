package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.admin.RuleSetResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.RuleSetSaveRequestDTO;
import vip.changpeng.myi18n.cases.policy.IRuleCase;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.types.common.Response;

@RestController
@RequestMapping("/api/v1/admin/rules")
public class RuleController {

    @Resource
    private IRuleCase ruleCase;
    @Resource
    private IControlAuditCase auditCase;

    @GetMapping
    @PreAuthorize("@ss.hasPermi('i18n:rule:list')")
    public Response<RuleSetResponseDTO> load(@RequestParam(required = false, defaultValue = "default") String scope) {
        return Response.ok(ruleCase.load(scope));
    }

    @PutMapping
    @PreAuthorize("@ss.hasPermi('i18n:rule:edit')")
    public Response<RuleSetResponseDTO> save(@RequestBody RuleSetSaveRequestDTO request,
                                             @RequestHeader(value = "X-Operator", required = false) String operator) {
        RuleSetResponseDTO result = ruleCase.save(request, operator);
        String scope = request.getScope() == null ? "default" : request.getScope();
        auditCase.record("RULE_SET", scope, "SAVE", null, result, operator);
        return Response.ok(result);
    }
}
