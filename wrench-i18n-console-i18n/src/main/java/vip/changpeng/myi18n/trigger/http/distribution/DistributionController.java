package vip.changpeng.myi18n.trigger.http.distribution;

import jakarta.annotation.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.changpeng.myi18n.api.constant.I18nProtocolConstants;
import vip.changpeng.myi18n.api.dto.inner.DistributionPointerDTO;
import vip.changpeng.myi18n.cases.release.IDistributionCase;

import java.util.concurrent.TimeUnit;

/**
 * 快照分发接口：数据面按 pointer → manifest → blob 顺序拉取。
 */
@RestController
@RequestMapping("/inner/v1/distribution")
public class DistributionController {

    @Resource
    private IDistributionCase distributionCase;

    @GetMapping("/pointer")
    public ResponseEntity<DistributionPointerDTO> pointer(
            @RequestParam(defaultValue = "default") String scope,
            @RequestHeader(value = I18nProtocolConstants.HEADER_INTERNAL_TOKEN, required = false) String token) {
        if (!distributionCase.tokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(distributionCase.pointer(scope));
    }

    @GetMapping("/manifests/{version}")
    public ResponseEntity<byte[]> manifest(@PathVariable long version,
                                           @RequestHeader(value = I18nProtocolConstants.HEADER_INTERNAL_TOKEN, required = false) String token) {
        if (!distributionCase.tokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        byte[] bytes = distributionCase.manifest(version);
        if (bytes == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .cacheControl(CacheControl.noStore())
                .body(bytes);
    }

    @GetMapping("/blobs/{sha256}")
    public ResponseEntity<byte[]> blob(@PathVariable String sha256,
                                       @RequestHeader(value = I18nProtocolConstants.HEADER_INTERNAL_TOKEN, required = false) String token) {
        if (!distributionCase.tokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        byte[] bytes = distributionCase.blob(sha256);
        if (bytes == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/gzip"))
                .cacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic().immutable())
                .header(I18nProtocolConstants.HEADER_CHECKSUM, "sha256:" + sha256)
                .body(bytes);
    }
}
