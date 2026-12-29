package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.admin.MissingKeyStatDTO;
import vip.changpeng.myi18n.cases.release.IMissingKeyStatCase;
import vip.changpeng.myi18n.types.common.Response;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/missing-keys")
public class MissingKeyController {

    @Resource
    private IMissingKeyStatCase missingKeyStatCase;

    @GetMapping
    @PreAuthorize("@ss.hasPermi('i18n:missing:list')")
    public Response<List<MissingKeyStatDTO>> list(@RequestParam(required = false) String namespace,
                                                  @RequestParam(required = false, defaultValue = "100") int limit) {
        return Response.ok(missingKeyStatCase.list(namespace, limit));
    }
}
