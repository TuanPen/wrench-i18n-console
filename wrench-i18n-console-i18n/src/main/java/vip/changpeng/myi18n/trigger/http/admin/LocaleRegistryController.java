package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.admin.LocaleResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.LocaleSaveRequestDTO;
import vip.changpeng.myi18n.cases.catalog.ILocaleRegistryCase;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.types.common.Response;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/locales")
public class LocaleRegistryController {

    @Resource
    private ILocaleRegistryCase localeRegistryCase;
    @Resource
    private IControlAuditCase auditCase;

    @GetMapping
    @PreAuthorize("@ss.hasPermi('i18n:locale:list')")
    public Response<List<LocaleResponseDTO>> list() {
        return Response.ok(localeRegistryCase.list());
    }

    @PutMapping
    @PreAuthorize("@ss.hasPermi('i18n:locale:edit')")
    public Response<LocaleResponseDTO> save(@RequestBody @Valid LocaleSaveRequestDTO request,
                                            @RequestHeader(value = "X-Operator", required = false) String operator) {
        LocaleResponseDTO result = localeRegistryCase.save(request, operator);
        auditCase.record("LOCALE", request.getLocaleTag(), "SAVE", null, result, operator);
        return Response.ok(result);
    }
}
