package vip.changpeng.myi18n.cases.release.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.api.dto.inner.SimulateRequestDTO;
import vip.changpeng.myi18n.api.dto.inner.SimulateResultDTO;
import vip.changpeng.myi18n.api.dto.admin.SimulateSampleDTO;
import vip.changpeng.myi18n.cases.release.ISimulateCase;
import vip.changpeng.myi18n.domain.release.adapter.repository.ISimulateSampleRepository;
import vip.changpeng.myi18n.domain.release.model.entity.SimulateSampleEntity;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class SimulateCaseImpl implements ISimulateCase {

    private static final int MAX_BODY_BYTES = 1024 * 1024;
    private static final int MAX_SAMPLES = 100;
    private static final int MAX_RETRIES_LIMIT = 5;
    private static final Set<Integer> RETRYABLE_STATUS = Set.of(429, 500, 502, 503, 504);

    @Resource
    private ISimulateSampleRepository sampleRepository;
    @Resource
    private ObjectMapper objectMapper;

    @Value("${wrench.i18n.control.simulate.sidecar-url:http://127.0.0.1:18080}")
    private String sidecarUrl;
    @Value("${wrench.i18n.control.simulate.timeout-ms:3000}")
    private long timeoutMs;
    @Value("${wrench.i18n.control.simulate.connect-timeout-ms:1000}")
    private long connectTimeoutMs;
    @Value("${wrench.i18n.control.simulate.max-retries:2}")
    private int maxRetries;
    @Value("${wrench.i18n.control.simulate.retry-backoff-ms:100}")
    private long retryBackoffMs;
    @Value("${wrench.i18n.control.simulate.internal-token:${wrench.i18n.control.internal-token:}}")
    private String internalToken;

    @Override
    public SimulateResultDTO simulate(SimulateRequestDTO request) {
        SimulateRequestDTO payload = request == null ? SimulateRequestDTO.builder().body("").build() : request;
        if (payload.getBody() != null && payload.getBody().getBytes(StandardCharsets.UTF_8).length > MAX_BODY_BYTES) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "body 超过 1MB 上限");
        }
        String base = sidecarUrl.endsWith("/") ? sidecarUrl.substring(0, sidecarUrl.length() - 1) : sidecarUrl;
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "请求序列化失败: " + e.getMessage());
        }
        long safeTimeout = Math.max(100, timeoutMs);
        long safeConnect = Math.max(100, Math.min(connectTimeoutMs, safeTimeout));
        int retries = Math.max(0, Math.min(maxRetries, MAX_RETRIES_LIMIT));
        int attempts = retries + 1;
        long backoff = Math.max(0, retryBackoffMs);

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(safeConnect))
                .build();
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder(URI.create(base + "/inner/v1/simulate"))
                .timeout(Duration.ofMillis(safeTimeout))
                .header("Content-Type", "application/json");
        if (internalToken != null && !internalToken.isBlank()) {
            requestBuilder.header("X-Internal-Token", internalToken.trim());
        }
        HttpRequest httpRequest = requestBuilder
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                HttpResponse<String> response = client.send(httpRequest,
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                int status = response.statusCode();
                if (status / 100 == 2) {
                    try {
                        return objectMapper.readValue(response.body(), SimulateResultDTO.class);
                    } catch (Exception e) {
                        throw new AppException(ResponseCode.SYSTEM_ERROR,
                                "数据面模拟响应解析失败：" + e.getMessage());
                    }
                }
                if (status == 404) {
                    throw new AppException(ResponseCode.SYSTEM_ERROR,
                            "数据面未提供模拟接口 /inner/v1/simulate，请升级数据面（" + base + "）");
                }
                if (status / 100 == 4 && !RETRYABLE_STATUS.contains(status)) {
                    throw new AppException(ResponseCode.SYSTEM_ERROR,
                            "数据面模拟请求被拒绝：HTTP " + status);
                }
                if (!RETRYABLE_STATUS.contains(status) || attempt == attempts) {
                    throw new AppException(ResponseCode.SYSTEM_ERROR,
                            "数据面模拟失败：HTTP " + status + "（已尝试 " + attempt + " 次）");
                }
                log.warn("simulate attempt {}/{} failed with HTTP {}", attempt, attempts, status);
            } catch (AppException e) {
                throw e;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AppException(ResponseCode.SYSTEM_ERROR, "数据面模拟请求被中断");
            } catch (HttpTimeoutException e) {
                if (attempt == attempts) {
                    throw new AppException(ResponseCode.SYSTEM_ERROR,
                            "数据面模拟超时（单次 " + safeTimeout + "ms，已尝试 " + attempt + " 次）");
                }
                log.warn("simulate attempt {}/{} timed out after {}ms", attempt, attempts, safeTimeout);
            } catch (IOException e) {
                if (attempt == attempts) {
                    throw new AppException(ResponseCode.SYSTEM_ERROR,
                            "无法连接数据面模拟接口（" + base + "），已尝试 " + attempt + " 次："
                                    + e.getClass().getSimpleName());
                }
                log.warn("simulate attempt {}/{} connection failed: {}", attempt, attempts,
                        e.getClass().getSimpleName());
            }
            if (attempt < attempts && backoff > 0) {
                try {
                    Thread.sleep(backoff * attempt);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new AppException(ResponseCode.SYSTEM_ERROR, "数据面模拟请求被中断");
                }
            }
        }
        throw new AppException(ResponseCode.SYSTEM_ERROR, "数据面模拟失败");
    }

    @Override
    public List<SimulateSampleDTO> listSamples() {
        List<SimulateSampleDTO> result = new ArrayList<>();
        for (SimulateSampleEntity entity : sampleRepository.list(MAX_SAMPLES)) {
            result.add(toDTO(entity));
        }
        return result;
    }

    @Override
    public SimulateSampleDTO saveSample(SimulateSampleDTO sample, String operator) {
        if (sample == null || sample.getName() == null || sample.getName().isBlank()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "name is required");
        }
        if (sample.getBody() != null && sample.getBody().getBytes(StandardCharsets.UTF_8).length > MAX_BODY_BYTES) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "body 超过 1MB 上限");
        }
        SimulateSampleEntity entity = SimulateSampleEntity.builder()
                .id(sample.getId())
                .name(sample.getName().trim())
                .route(sample.getRoute())
                .contentType(sample.getContentType())
                .locale(sample.getLocale())
                .acceptLanguage(sample.getAcceptLanguage())
                .userLocale(sample.getUserLocale())
                .cookieLocale(sample.getCookieLocale())
                .routeDefaultLocale(sample.getRouteDefaultLocale())
                .optOut(Boolean.TRUE.equals(sample.getOptOut()))
                .body(sample.getBody())
                .createdBy(operator == null || operator.isBlank() ? "admin" : operator.trim())
                .createTime(LocalDateTime.now())
                .build();
        return toDTO(sampleRepository.save(entity));
    }

    @Override
    public void deleteSample(Long id) {
        if (id == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "id is required");
        }
        sampleRepository.delete(id);
    }

    private static SimulateSampleDTO toDTO(SimulateSampleEntity e) {
        return SimulateSampleDTO.builder()
                .id(e.getId())
                .name(e.getName())
                .route(e.getRoute())
                .contentType(e.getContentType())
                .locale(e.getLocale())
                .acceptLanguage(e.getAcceptLanguage())
                .userLocale(e.getUserLocale())
                .cookieLocale(e.getCookieLocale())
                .routeDefaultLocale(e.getRouteDefaultLocale())
                .optOut(Boolean.TRUE.equals(e.getOptOut()))
                .body(e.getBody())
                .createdBy(e.getCreatedBy())
                .createTime(e.getCreateTime())
                .build();
    }
}
