package vip.changpeng.myi18n.infrastructure.gateway.control;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.domain.collab.adapter.port.IMachineTranslationPort;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 机翻适配：provider=http 走通用 HTTP 协议（POST {sourceLocale,targetLocale,texts} -> {translations:[]}）；
 * provider=baidu 走百度翻译通用文本翻译接口（APP ID/密钥在 https://fanyi-api.baidu.com/manage/developer 申请）。
 * 未配置时明确报未配置，结果不落库、必须人工审校。
 */
@Service
public class MachineTranslationGatewayService implements IMachineTranslationPort {

    private static final String BAIDU_DEFAULT_ENDPOINT =
            "https://fanyi-api.baidu.com/api/trans/vip/translate";
    private static final String BAIDU_PROVIDER = "baidu";

    /** 百度通用文本翻译语言代码，键为语言主标签（小写） */
    private static final Map<String, String> BAIDU_PRIMARY_LANG = Map.ofEntries(
            Map.entry("zh", "zh"), Map.entry("en", "en"), Map.entry("ja", "jp"), Map.entry("ko", "kor"),
            Map.entry("fr", "fra"), Map.entry("es", "spa"), Map.entry("de", "de"), Map.entry("ru", "ru"),
            Map.entry("it", "it"), Map.entry("pt", "pt"), Map.entry("ar", "ara"), Map.entry("th", "th"),
            Map.entry("vi", "vie"), Map.entry("nl", "nl"), Map.entry("pl", "pl"), Map.entry("tr", "tr"),
            Map.entry("id", "id"), Map.entry("ms", "ms"), Map.entry("hi", "hi"), Map.entry("fi", "fin"),
            Map.entry("cs", "cs"), Map.entry("da", "dan"), Map.entry("el", "el"), Map.entry("hu", "hu"),
            Map.entry("nb", "nor"), Map.entry("no", "nor"), Map.entry("ro", "rom"), Map.entry("sv", "swe"),
            Map.entry("uk", "uk"), Map.entry("he", "heb"), Map.entry("fa", "fa")
    );

    /** 完整标签的显式映射（繁体中文对应 cht） */
    private static final Map<String, String> BAIDU_FULL_TAG_LANG = Map.of(
            "zh-cn", "zh", "zh-sg", "zh", "zh-hans", "zh",
            "zh-tw", "cht", "zh-hk", "cht", "zh-mo", "cht", "zh-hant", "cht"
    );

    @Resource
    private ObjectMapper objectMapper;
    @Value("${wrench.i18n.control.collab.mt.provider:http}")
    private String provider;
    @Value("${wrench.i18n.control.collab.mt.endpoint:}")
    private String endpoint;
    @Value("${wrench.i18n.control.collab.mt.api-key:}")
    private String apiKey;
    @Value("${wrench.i18n.control.collab.mt.app-id:}")
    private String appId;
    @Value("${wrench.i18n.control.collab.mt.secret-key:}")
    private String secretKey;
    @Value("${wrench.i18n.control.collab.mt.timeout-ms:3000}")
    private long timeoutMs;
    @Value("${wrench.i18n.control.collab.mt.rate-limit-backoff-ms:1000}")
    private long rateLimitBackoffMs = 1000L;

    @Override
    public List<String> translate(String sourceLocale, String targetLocale, List<String> texts) {
        if (BAIDU_PROVIDER.equalsIgnoreCase(trim(provider))) {
            return translateByBaidu(sourceLocale, targetLocale, texts);
        }
        return translateByHttp(sourceLocale, targetLocale, texts);
    }

    /** 通用 HTTP 机翻接口：POST {sourceLocale,targetLocale,texts}，响应 {"translations":[...]} */
    private List<String> translateByHttp(String sourceLocale, String targetLocale, List<String> texts) {
        if (endpoint == null || endpoint.isBlank()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER,
                    "未配置机翻接口（wrench.i18n.control.collab.mt.endpoint）");
        }
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("sourceLocale", sourceLocale);
            body.put("targetLocale", targetLocale);
            body.put("texts", texts);
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(endpoint.trim()))
                    .timeout(Duration.ofMillis(Math.max(100, timeoutMs)))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body),
                            StandardCharsets.UTF_8));
            if (apiKey != null && !apiKey.isBlank()) {
                builder.header("Authorization", "Bearer " + apiKey.trim());
            }
            HttpResponse<String> response = send(builder.build());
            if (response.statusCode() / 100 != 2) {
                throw new AppException(ResponseCode.SYSTEM_ERROR,
                        "机翻接口返回 HTTP " + response.statusCode());
            }
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode arr = root.isArray() ? root : root.path("translations");
            List<String> out = new ArrayList<>();
            if (arr.isArray()) {
                arr.forEach(n -> out.add(n.isTextual() ? n.asText() : n.toString()));
            }
            if (out.size() != texts.size()) {
                throw new AppException(ResponseCode.SYSTEM_ERROR,
                        "机翻接口返回条数不一致：期望 " + texts.size() + " 实际 " + out.size());
            }
            return out;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "机翻调用失败：" + e.getMessage());
        }
    }

    /** 百度翻译通用文本翻译：一次请求多个文本用换行拼接，按返回行对应；条数不一致时逐条补翻 */
    private List<String> translateByBaidu(String sourceLocale, String targetLocale, List<String> texts) {
        if (isBlank(appId) || isBlank(secretKey)) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER,
                    "未配置百度翻译 APP ID 或密钥（wrench.i18n.control.collab.mt.app-id / secret-key）");
        }
        String from = baiduLang(sourceLocale);
        String to = baiduLang(targetLocale);
        String q = String.join("\n", texts);
        List<String> batch = requestBaidu(from, to, q);
        if (batch.size() == texts.size()) {
            return batch;
        }
        // 文本内含换行时百度会按行拆分，批量条数与传入不一致：逐条翻译保证一一对应
        List<String> singles = new ArrayList<>(texts.size());
        for (String text : texts) {
            List<String> one = requestBaidu(from, to, text);
            singles.add(String.join("\n", one));
        }
        return singles;
    }

    /** 百度标准版 QPS=1，触发 54003/54005 限流时退避重试（最多 2 次） */
    private List<String> requestBaidu(String from, String to, String q) {
        int maxRetries = 2;
        for (int attempt = 0; ; attempt++) {
            try {
                return requestBaiduOnce(from, to, q);
            } catch (BaiduRateLimitException e) {
                if (attempt >= maxRetries) {
                    throw new AppException(ResponseCode.SYSTEM_ERROR, e.getMessage());
                }
                try {
                    Thread.sleep(Math.max(1, rateLimitBackoffMs));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new AppException(ResponseCode.SYSTEM_ERROR, "机翻请求被中断");
                }
            }
        }
    }

    private List<String> requestBaiduOnce(String from, String to, String q) {
        String salt = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        String sign = md5Hex(trim(appId) + q + salt + trim(secretKey));
        String form = "q=" + urlEncode(q)
                + "&from=" + urlEncode(from)
                + "&to=" + urlEncode(to)
                + "&appid=" + urlEncode(trim(appId))
                + "&salt=" + urlEncode(salt)
                + "&sign=" + urlEncode(sign);
        String url = isBlank(endpoint) ? BAIDU_DEFAULT_ENDPOINT : endpoint.trim();
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofMillis(Math.max(100, timeoutMs)))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = send(request);
            if (response.statusCode() / 100 != 2) {
                throw new AppException(ResponseCode.SYSTEM_ERROR,
                        "百度翻译接口返回 HTTP " + response.statusCode());
            }
            JsonNode root = objectMapper.readTree(response.body());
            String errorCode = root.path("error_code").asText("");
            if (!errorCode.isBlank()) {
                String message = "百度翻译调用失败："
                        + baiduErrorMessage(errorCode, root.path("error_msg").asText(""));
                if ("54003".equals(errorCode) || "54005".equals(errorCode)) {
                    throw new BaiduRateLimitException(message);
                }
                throw new AppException(ResponseCode.SYSTEM_ERROR, message);
            }
            List<String> out = new ArrayList<>();
            JsonNode arr = root.path("trans_result");
            if (arr.isArray()) {
                arr.forEach(n -> out.add(n.path("dst").asText("")));
            }
            if (out.isEmpty()) {
                throw new AppException(ResponseCode.SYSTEM_ERROR, "百度翻译未返回译文");
            }
            return out;
        } catch (AppException e) {
            throw e;
        } catch (BaiduRateLimitException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "百度翻译调用失败：" + e.getMessage());
        }
    }

    private static final class BaiduRateLimitException extends RuntimeException {
        BaiduRateLimitException(String message) {
            super(message);
        }
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(Math.min(1000, Math.max(100, timeoutMs)))).build();
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AppException(ResponseCode.SYSTEM_ERROR, "机翻请求被中断");
        }
    }

    /** 规范化语言标签（zh-CN / zh_TW 等）为百度语言代码 */
    static String baiduLang(String locale) {
        if (isBlank(locale)) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "机翻语言不能为空");
        }
        String normalized = locale.trim().replace('_', '-').toLowerCase(Locale.ROOT);
        String full = BAIDU_FULL_TAG_LANG.get(normalized);
        if (full != null) {
            return full;
        }
        int dash = normalized.indexOf('-');
        String primary = dash > 0 ? normalized.substring(0, dash) : normalized;
        String code = BAIDU_PRIMARY_LANG.get(primary);
        if (code == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "百度翻译暂不支持该语言：" + locale);
        }
        return code;
    }

    static String md5Hex(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5").digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 algorithm not available", e);
        }
    }

    private static String baiduErrorMessage(String code, String msg) {
        String hint = switch (code) {
            case "52003" -> "APP ID 不正确或未开通通用文本翻译服务";
            case "54001" -> "签名错误，请检查密钥是否正确";
            case "54003" -> "访问频率受限（标准版 QPS=1），请稍后重试";
            case "54004" -> "账户余额不足";
            case "54005" -> "长 query 请求频繁，请稍后重试";
            case "58000" -> "客户端 IP 非法，请检查 IP 白名单配置";
            case "58001" -> "译文语言方向不支持";
            case "58002" -> "服务当前已关闭";
            default -> "";
        };
        String raw = isBlank(msg) ? "未知错误" : msg;
        if (hint.isEmpty()) {
            return raw + "（错误码 " + code + "）";
        }
        return hint + "（错误码 " + code + "，" + raw + "）";
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
