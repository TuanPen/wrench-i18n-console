package vip.changpeng.myi18n.infrastructure.gateway.control;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vip.changpeng.myi18n.types.exception.AppException;

import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MachineTranslationGatewayServiceTest {

    private static final String APP_ID = "20260000000000001";
    private static final String SECRET = "test-secret-key";

    private HttpServer server;
    private String baseUrl;
    private final MachineTranslationGatewayService service = new MachineTranslationGatewayService();

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/baidu";
        server.start();
        set("objectMapper", new ObjectMapper());
        set("timeoutMs", 3000L);
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void set(String name, Object value) throws Exception {
        Field field = MachineTranslationGatewayService.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, value);
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> params = new LinkedHashMap<>();
        for (String pair : body.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                params.put(URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8),
                        URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
            }
        }
        return params;
    }

    private void respond(String json) {
        server.createContext("/baidu", exchange -> {
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json;charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
    }

    @Test
    void baiduTranslatesBatchWithSignAndLanguageCodes() throws Exception {
        AtomicReference<Map<String, String>> captured = new AtomicReference<>();
        server.createContext("/baidu", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> params = parseForm(body);
            captured.set(params);
            String expectSign = MachineTranslationGatewayService.md5Hex(
                    params.get("appid") + params.get("q") + params.get("salt") + SECRET);
            String json = expectSign.equals(params.get("sign"))
                    ? "{\"from\":\"zh\",\"to\":\"jp\",\"trans_result\":[{\"src\":\"你好\",\"dst\":\"こんにちは\"},{\"src\":\"世界\",\"dst\":\"世界\"}]}"
                    : "{\"error_code\":\"54001\",\"error_msg\":\"Invalid Sign\"}";
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json;charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        set("provider", "baidu");
        set("endpoint", baseUrl);
        set("appId", APP_ID);
        set("secretKey", SECRET);

        List<String> out = service.translate("zh-CN", "ja-JP", List.of("你好", "世界"));

        assertEquals(List.of("こんにちは", "世界"), out);
        Map<String, String> params = captured.get();
        assertNotNull(params);
        assertEquals(APP_ID, params.get("appid"));
        assertEquals("zh", params.get("from"));
        assertEquals("jp", params.get("to"));
        assertEquals("你好\n世界", params.get("q"));
        assertEquals(32, params.get("sign").length());
    }

    @Test
    void baiduErrorCodeIsReported() throws Exception {
        respond("{\"error_code\":\"54001\",\"error_msg\":\"Invalid Sign\"}");
        set("provider", "baidu");
        set("endpoint", baseUrl);
        set("appId", APP_ID);
        set("secretKey", "wrong-secret");

        AppException ex = assertThrows(AppException.class,
                () -> service.translate("zh-CN", "en-US", List.of("你好")));
        assertTrue(ex.getMessage().contains("54001"));
        assertTrue(ex.getMessage().contains("签名"));
    }

    @Test
    void baiduMissingConfigFailsFast() throws Exception {
        set("provider", "baidu");
        set("appId", "");
        set("secretKey", "");

        AppException ex = assertThrows(AppException.class,
                () -> service.translate("zh-CN", "en-US", List.of("你好")));
        assertTrue(ex.getMessage().contains("未配置百度翻译"));
    }

    @Test
    void baiduFallsBackToPerTextWhenBatchCountDiffers() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        server.createContext("/baidu", exchange -> {
            calls.incrementAndGet();
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String q = parseForm(body).get("q");
            String json;
            if (q.contains("\n")) {
                json = "{\"trans_result\":[{\"src\":\"a\",\"dst\":\"A\"}]}";
            } else {
                json = "{\"trans_result\":[{\"src\":\"" + q + "\",\"dst\":\"[" + q + "]\"}]}";
            }
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        set("provider", "baidu");
        set("endpoint", baseUrl);
        set("appId", APP_ID);
        set("secretKey", SECRET);

        List<String> out = service.translate("zh-CN", "en-US", List.of("一", "二"));

        assertEquals(List.of("[一]", "[二]"), out);
        assertEquals(3, calls.get());
    }

    @Test
    void baiduLanguageMapping() {
        assertEquals("zh", MachineTranslationGatewayService.baiduLang("zh-CN"));
        assertEquals("cht", MachineTranslationGatewayService.baiduLang("zh-TW"));
        assertEquals("cht", MachineTranslationGatewayService.baiduLang("zh-HK"));
        assertEquals("en", MachineTranslationGatewayService.baiduLang("en-US"));
        assertEquals("jp", MachineTranslationGatewayService.baiduLang("ja-JP"));
        assertEquals("kor", MachineTranslationGatewayService.baiduLang("ko-KR"));
        assertEquals("spa", MachineTranslationGatewayService.baiduLang("es-ES"));
        assertEquals("fra", MachineTranslationGatewayService.baiduLang("fr-FR"));
        assertEquals("pt", MachineTranslationGatewayService.baiduLang("pt-BR"));
        assertThrows(AppException.class, () -> MachineTranslationGatewayService.baiduLang("xx-YY"));
    }

    @Test
    void baiduRetriesOnRateLimit() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        server.createContext("/baidu", exchange -> {
            int n = calls.incrementAndGet();
            exchange.getRequestBody().readAllBytes();
            String json = n <= 2
                    ? "{\"error_code\":\"54003\",\"error_msg\":\"Invalid Access Limit\"}"
                    : "{\"trans_result\":[{\"src\":\"你好\",\"dst\":\"Hello\"}]}";
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        set("provider", "baidu");
        set("endpoint", baseUrl);
        set("appId", APP_ID);
        set("secretKey", SECRET);
        set("rateLimitBackoffMs", 1L);

        assertEquals(List.of("Hello"), service.translate("zh-CN", "en-US", List.of("你好")));
        assertEquals(3, calls.get());
    }

    @Test
    void httpProviderStillWorks() throws Exception {
        server.createContext("/mock", exchange -> {
            byte[] bytes = "{\"translations\":[\"Hello\"]}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        set("provider", "http");
        set("endpoint", "http://127.0.0.1:" + server.getAddress().getPort() + "/mock");
        set("apiKey", "k");

        assertEquals(List.of("Hello"), service.translate("zh-CN", "en-US", List.of("你好")));
    }
}
