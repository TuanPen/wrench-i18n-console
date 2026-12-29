package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.admin.ReleaseScopeDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseScopeSaveRequestDTO;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.cases.release.IScopeCase;
import vip.changpeng.myi18n.types.common.Response;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/scopes")
public class ScopeController {

    @Resource
    private IScopeCase scopeCase;
    @Resource
    private IControlAuditCase auditCase;

    @GetMapping
    @PreAuthorize("@ss.hasPermi('i18n:scope:list')")
    public Response<List<ReleaseScopeDTO>> list() {
        return Response.ok(scopeCase.list());
    }

    @PutMapping
    @PreAuthorize("@ss.hasPermi('i18n:scope:edit')")
    public Response<ReleaseScopeDTO> save(@RequestBody ReleaseScopeSaveRequestDTO request,
                                          @RequestHeader(value = "X-Operator", required = false) String operator) {
        ReleaseScopeDTO result = scopeCase.save(request, operator);
        auditCase.record("SCOPE", result.getScope(), "SAVE", null, result, operator);
        return Response.ok(result);
    }

    @DeleteMapping("/{scope}")
    @PreAuthorize("@ss.hasPermi('i18n:scope:edit')")
    public Response<Void> delete(@PathVariable String scope,
                                 @RequestHeader(value = "X-Operator", required = false) String operator) {
        scopeCase.delete(scope, operator);
        auditCase.record("SCOPE", scope, "DELETE", null, null, operator);
        return Response.ok();
    }
}
