package vip.changpeng.myi18n.console.web.dashboard;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * 首页探测数据面状态：实时记录探测耗时，并在内存中保留最近若干次采样以计算趋势。
 * 采样仅在控制台实例内有效，重启后重新建立基线。
 */
@Component
public class SidecarProbe {

    private static final Logger log = LoggerFactory.getLogger(SidecarProbe.class);
    private static final int MAX_SAMPLES = 20;
    private static final int AVG_WINDOW = 5;

    @Value("${wrench.i18n.control.simulate.sidecar-url:http://127.0.0.1:18080}")
    private String sidecarUrl;
    @Value("${wrench.i18n.control.simulate.internal-token:${wrench.i18n.control.internal-token:}}")
    private String internalToken;
    @Value("${wrench.i18n.control.dashboard.probe-timeout-ms:1200}")
    private long timeoutMs;

    private final ObjectMapper objectMapper;
    private final Deque<Sample> samples = new ConcurrentLinkedDeque<>();
    private volatile HttpClient httpClient;

    public SidecarProbe(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ProbeResult probe() {
        return probe(true);
    }

    /** 启动时预热客户端与连接，不计入采样，避免首个真实请求把冷启动开销算成数据面延迟 */
    @PostConstruct
    public void warmUp() {
        probe(false);
    }

    private ProbeResult probe(boolean record) {
        long started = System.nanoTime();
        boolean ok = false;
        boolean ready = false;
        long version = 0;
        int shardCount = 0;
        int loadedShardCount = 0;
        LocalDateTime lastRefreshAt = null;
        String lastError = null;
        try {
            String base = sidecarUrl == null ? "" : sidecarUrl.replaceAll("/+$", "");
            long timeout = Math.max(200, timeoutMs);
            HttpClient client = httpClient();
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + "/inner/v1/status"))
                    .timeout(Duration.ofMillis(timeout))
                    .GET();
            if (internalToken != null && !internalToken.isBlank()) {
                builder.header("X-Internal-Token", internalToken.trim());
            }
            HttpResponse<String> response = client.send(builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                ok = true;
                ready = root.path("ready").asBoolean(false);
                version = root.path("version").asLong(0);
                shardCount = root.path("shardCount").asInt(0);
                loadedShardCount = root.path("loadedShardCount").asInt(0);
                lastRefreshAt = parseTime(root.path("lastRefreshAt").asText(null));
                String err = root.path("lastError").asText(null);
                lastError = err == null || err.isBlank() ? null : err;
            } else {
                lastError = "数据面返回 HTTP " + response.statusCode();
            }
        } catch (Exception e) {
            lastError = e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
            log.debug("sidecar probe failed: {}", lastError);
        }
        long latencyMs = Math.max(0, (System.nanoTime() - started) / 1_000_000);
        LocalDateTime at = LocalDateTime.now();

        Sample previous = record ? samples.peekLast() : null;
        if (record) {
            samples.addLast(new Sample(latencyMs, loadedShardCount, at));
            while (samples.size() > MAX_SAMPLES) {
                samples.pollFirst();
            }
        }
        return new ProbeResult(ok, ready, version, shardCount, loadedShardCount, lastRefreshAt, lastError,
                latencyMs, at,
                previous == null ? null : previous.latencyMs,
                previous == null ? null : previous.loadedShardCount,
                record ? averageLatency() : null);
    }

    /** 复用客户端连接，避免把每次建连开销算进数据面响应延迟 */
    private HttpClient httpClient() {
        HttpClient client = httpClient;
        if (client == null) {
            synchronized (this) {
                client = httpClient;
                if (client == null) {
                    client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofMillis(Math.min(500, Math.max(200, timeoutMs))))
                            .version(HttpClient.Version.HTTP_1_1)
                            .build();
                    httpClient = client;
                }
            }
        }
        return client;
    }

    private Long averageLatency() {
        List<Sample> snapshot = new ArrayList<>(samples);
        if (snapshot.isEmpty()) {
            return null;
        }
        int from = Math.max(0, snapshot.size() - AVG_WINDOW);
        long sum = 0;
        for (int i = from; i < snapshot.size(); i++) {
            sum += snapshot.get(i).latencyMs;
        }
        return Math.round(sum * 1.0 / (snapshot.size() - from));
    }

    private static LocalDateTime parseTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(text.trim());
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** 单次探测结果，previous/avg 为空表示尚无历史基线 */
    public record ProbeResult(boolean ok, boolean ready, long version, int shardCount, int loadedShardCount,
                              LocalDateTime lastRefreshAt, String lastError, long latencyMs, LocalDateTime at,
                              Long previousLatencyMs, Integer previousLoadedShardCount, Long avgLatencyMs) {
    }

    private record Sample(long latencyMs, int loadedShardCount, LocalDateTime at) {
    }
}
