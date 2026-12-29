package vip.changpeng.myi18n.trigger.http.admin;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.dto.inner.SimulateRequestDTO;
import vip.changpeng.myi18n.api.dto.inner.SimulateResultDTO;
import vip.changpeng.myi18n.api.dto.admin.SimulateSampleDTO;
import vip.changpeng.myi18n.cases.release.ISimulateCase;
import vip.changpeng.myi18n.types.common.Response;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/simulate")
public class SimulateController {

    @Resource
    private ISimulateCase simulateCase;

    @PostMapping
    @PreAuthorize("@ss.hasPermi('i18n:simulate:run')")
    public Response<SimulateResultDTO> simulate(@RequestBody SimulateRequestDTO request) {
        return Response.ok(simulateCase.simulate(request));
    }

    @GetMapping("/samples")
    @PreAuthorize("@ss.hasPermi('i18n:simulate:run')")
    public Response<List<SimulateSampleDTO>> samples() {
        return Response.ok(simulateCase.listSamples());
    }

    @PostMapping("/samples")
    @PreAuthorize("@ss.hasPermi('i18n:simulate:run')")
    public Response<SimulateSampleDTO> saveSample(@RequestBody @Valid SimulateSampleDTO sample,
                                                  @RequestHeader(value = "X-Operator", required = false) String operator) {
        return Response.ok(simulateCase.saveSample(sample, operator));
    }

    @DeleteMapping("/samples/{id}")
    @PreAuthorize("@ss.hasPermi('i18n:simulate:run')")
    public Response<Void> deleteSample(@PathVariable Long id) {
        simulateCase.deleteSample(id);
        return Response.ok();
    }
}
