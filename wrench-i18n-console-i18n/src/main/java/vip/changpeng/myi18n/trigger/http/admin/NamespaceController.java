package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.admin.NamespaceResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.NamespaceSaveRequestDTO;
import vip.changpeng.myi18n.cases.catalog.INamespaceCase;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.types.common.Response;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/namespaces")
public class NamespaceController {

    @Resource
    private INamespaceCase namespaceCase;
    @Resource
    private IControlAuditCase auditCase;

    @GetMapping
    @PreAuthorize("@ss.hasPermi('i18n:namespace:list')")
    public Response<List<NamespaceResponseDTO>> list() {
        return Response.ok(namespaceCase.list());
    }

    @PostMapping
    @PreAuthorize("@ss.hasPermi('i18n:namespace:edit')")
    public Response<NamespaceResponseDTO> create(@RequestBody @Valid NamespaceSaveRequestDTO request,
                                                 @RequestHeader(value = "X-Operator", required = false) String operator) {
        NamespaceResponseDTO result = namespaceCase.create(request);
        auditCase.record("NAMESPACE", request.getNamespace(), "CREATE", null, result, operator);
        return Response.ok(result);
    }

    @PutMapping
    @PreAuthorize("@ss.hasPermi('i18n:namespace:edit')")
    public Response<NamespaceResponseDTO> save(@RequestBody @Valid NamespaceSaveRequestDTO request,
                                               @RequestHeader(value = "X-Operator", required = false) String operator) {
        NamespaceResponseDTO result = namespaceCase.save(request);
        auditCase.record("NAMESPACE", request.getNamespace(), "SAVE", null, result, operator);
        return Response.ok(result);
    }
}
