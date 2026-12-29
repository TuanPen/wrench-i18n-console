package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.admin.MappingSetResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.MappingSetSaveRequestDTO;
import vip.changpeng.myi18n.cases.policy.IMappingCase;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.types.common.Response;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/mapping-sets")
public class MappingSetController {

    @Resource
    private IMappingCase mappingCase;
    @Resource
    private IControlAuditCase auditCase;

    @GetMapping
    @PreAuthorize("@ss.hasPermi('i18n:mapping:list')")
    public Response<List<MappingSetResponseDTO>> list() {
        return Response.ok(mappingCase.list());
    }

    @PutMapping
    @PreAuthorize("@ss.hasPermi('i18n:mapping:edit')")
    public Response<MappingSetResponseDTO> save(@RequestBody @Valid MappingSetSaveRequestDTO request,
                                                @RequestHeader(value = "X-Operator", required = false) String operator) {
        MappingSetResponseDTO result = mappingCase.save(request, operator);
        auditCase.record("MAPPING_SET", request.getId(), "SAVE", null, result, operator);
        return Response.ok(result);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('i18n:mapping:edit')")
    public Response<Void> delete(@PathVariable String id,
                                 @RequestHeader(value = "X-Operator", required = false) String operator) {
        mappingCase.delete(id);
        auditCase.record("MAPPING_SET", id, "DELETE", null, null, operator);
        return Response.ok();
    }
}
