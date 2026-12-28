package vip.changpeng.myi18n.console.web.dashboard;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.types.common.Response;

/**
 * 首页指标概览：供控制台首页指标卡片展示，登录即可访问。
 */
@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    @GetMapping("/overview")
    public Response<DashboardOverviewDTO> overview(@RequestParam(required = false) String scope) {
        return Response.ok(dashboardService.overview(scope));
    }
}
