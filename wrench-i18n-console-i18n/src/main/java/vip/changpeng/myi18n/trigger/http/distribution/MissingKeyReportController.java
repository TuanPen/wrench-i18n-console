package vip.changpeng.myi18n.trigger.http.distribution;

import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.constant.I18nProtocolConstants;
import vip.changpeng.myi18n.api.dto.inner.MissingKeyReportDTO;
import vip.changpeng.myi18n.cases.release.IDistributionCase;
import vip.changpeng.myi18n.cases.release.IMissingKeyStatCase;

import java.util.List;

/**
 * 数据面缺失词条统计上报入口（内部令牌校验）。
 */
@RestController
@RequestMapping("/inner/v1/distribution")
public class MissingKeyReportController {

    @Resource
    private IDistributionCase distributionCase;
    @Resource
    private IMissingKeyStatCase missingKeyStatCase;

    @PostMapping("/missing-keys")
    public ResponseEntity<Void> report(@RequestBody List<MissingKeyReportDTO> items,
                                       @RequestHeader(value = I18nProtocolConstants.HEADER_INTERNAL_TOKEN,
                                               required = false) String token) {
        if (!distributionCase.tokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        missingKeyStatCase.report(items);
        return ResponseEntity.ok().build();
    }
}
