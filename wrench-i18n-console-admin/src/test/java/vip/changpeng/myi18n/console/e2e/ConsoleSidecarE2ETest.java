package vip.changpeng.myi18n.console.e2e;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import vip.changpeng.myi18n.cases.runtime.ISnapshotCase;
import vip.changpeng.myi18n.console.WrenchI18nConsoleApplication;
import vip.changpeng.myi18n.console.system.service.ISysConfigService;

import javax.sql.DataSource;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 基于 Testcontainers（MySQL + Redis）的端到端集成测试：
 * 控制台启动并自动执行 Flyway → 登录与权限 → 配置词条/规则 → 审校门禁 → 发布 →
 * 数据面快照同步 → 转换 → 热更新 → 回滚 → 应急总闸 → 审计。
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(classes = WrenchI18nConsoleApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "logging.level.vip.changpeng.myi18n.console=warn",
                "logging.level.vip.changpeng.myi18n=warn",
                "logging.level.org.springframework=warn",
                "wrench.i18n.control.release.require-approval=true",
                "console.maintenance.enabled=true",
                "console.maintenance.interval-ms=1000",
                "console.maintenance.initial-delay-ms=1000"
        })
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ConsoleSidecarE2ETest {

    private static final String INTERNAL_TOKEN = "e2e-internal-token";
    private static final String DIST_DIR = tempDir("wrench-e2e-dist");
    private static final String SIDECAR_DATA_DIR = tempDir("wrench-e2e-sidecar");

    static final MySQLContainer<?> MYSQL = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"))
            .withDatabaseName("wrench_i18n_console")
            .withUsername("root")
            .withPassword("root");

    static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    static {
        // 容器先于 Spring 上下文启动，确保动态属性可读取映射端口
        if (org.testcontainers.DockerClientFactory.instance().isDockerAvailable()) {
            MYSQL.start();
            REDIS.start();
        }
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.druid.master.url", () ->
                "jdbc:mysql://" + MYSQL.getHost() + ":" + MYSQL.getMappedPort(3306)
                        + "/wrench_i18n_console?useUnicode=true&characterEncoding=utf8&useSSL=false"
                        + "&allowPublicKeyRetrieval=true&serverTimezone=GMT%2B8");
        registry.add("spring.datasource.druid.master.username", MYSQL::getUsername);
        registry.add("spring.datasource.druid.master.password", MYSQL::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("wrench.i18n.control.internal-token", () -> INTERNAL_TOKEN);
        registry.add("wrench.i18n.control.distribution.type", () -> "local");
        registry.add("wrench.i18n.control.distribution.local-dir", () -> DIST_DIR);
    }

    @LocalServerPort
    private int consolePort;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ISysConfigService configService;

    private final RestTemplate rawRestTemplate = new RestTemplate();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String adminToken;
    private String editorToken;
    private String translatorToken;

    @Test
    void fullLifecycleFromConsoleConfigToSidecarTransform() throws Exception {
        String consoleUrl = "http://127.0.0.1:" + consolePort;

        // 1. 启动与 Flyway 迁移：健康检查、种子数据与菜单
        JsonNode health = readJson(rawGet(consoleUrl + "/actuator/health"));
        assertEquals("UP", health.path("status").asText());

        // 2. 测试环境关闭验证码，避免依赖图形验证码；清理演示案例种子数据，避免与用例数据冲突
        disableCaptcha();
        cleanDemoSeed();
        createUser("editor_e2e", 101, "编辑E2E");
        createUser("translator_e2e", 102, "译员E2E");
        adminToken = login("admin", "admin123");
        editorToken = login("editor_e2e", "admin123");
        translatorToken = login("translator_e2e", "admin123");
        assertTrue(adminToken.length() > 10);

        // 2.1 首次登录强制改密：改密前除个人中心改密外接口均 403；改密后放行
        JsonNode adminInfo = readJson(rawGetWithToken(consoleUrl + "/getInfo", adminToken));
        assertTrue(adminInfo.path("forceChangePwd").asBoolean(), "首次登录应标记强制改密：" + adminInfo);
        HttpHeaders pwdHeaders = new HttpHeaders();
        pwdHeaders.setBearerAuth(adminToken);
        pwdHeaders.setContentType(MediaType.APPLICATION_JSON);
        int blockedStatus;
        String blockedBody;
        try {
            ResponseEntity<String> blocked = rawRestTemplate.exchange(consoleUrl + "/api/v1/admin/namespaces",
                    HttpMethod.GET, new HttpEntity<>(pwdHeaders), String.class);
            blockedStatus = blocked.getStatusCode().value();
            blockedBody = blocked.getBody();
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            blockedStatus = e.getStatusCode().value();
            blockedBody = e.getResponseBodyAsString();
        }
        assertEquals(403, blockedStatus, "未改密前管理接口应被拒绝");
        assertTrue(blockedBody.contains("首次登录必须修改初始密码"), blockedBody);
        ResponseEntity<String> changed = rawRestTemplate.exchange(consoleUrl + "/system/user/profile/updatePwd",
                HttpMethod.PUT, new HttpEntity<>(Map.of("oldPassword", "admin123", "newPassword", "Admin@12345"), pwdHeaders),
                String.class);
        assertEquals(200, changed.getStatusCode().value());
        assertTrue(changed.getBody().contains("\"code\":200"), "改密响应异常：" + changed.getBody());
        JsonNode adminInfoAfter = readJson(rawGetWithToken(consoleUrl + "/getInfo", adminToken));
        assertFalse(adminInfoAfter.path("forceChangePwd").asBoolean(), "改密后不应再强制改密");

        // 3. 未登录访问管理接口被拒绝
        ResponseEntity<String> unauthorized = rawRestTemplate.getForEntity(
                consoleUrl + "/api/v1/admin/pointer", String.class);
        assertTrue(unauthorized.getStatusCode().value() == 401
                || unauthorized.getBody().contains("\"code\":401"));

        // 4. 管理接口：命名空间、词条、映射集、规则
        assertSuccess(admin(HttpMethod.POST, "/namespaces", Map.of(
                "namespace", "order",
                "appChannel", "api",
                "missingPolicy", "DEFAULT_LOCALE",
                "enabled", true,
                "embeddedMarkerEnabled", false)));

        long summaryId = createKey("items", "summary",
                "共 {n, plural, other {# 件商品}}",
                "{n, plural, one {# item} other {# items}}", "ICU");
        long cancelId = createKey("action", "cancel", "取消订单", "Cancel order", "PLAIN");
        long detailId = createKey("action", "detail", "查看详情", "View details", "PLAIN");

        assertSuccess(admin(HttpMethod.PUT, "/mapping-sets", Map.of(
                "id", "order-status",
                "namespace", "order",
                "matchWholeValue", false,
                "enabled", true,
                "entries", List.of(
                        Map.of("sourceValue", "PAID", "locale", "zh-CN", "targetValue", "已支付"),
                        Map.of("sourceValue", "PAID", "locale", "en-US", "targetValue", "Paid")))));

        assertSuccess(admin(HttpMethod.PUT, "/rules", Map.of(
                "scope", "default",
                "rules", List.of(Map.of(
                        "name", "order-api",
                        "enabled", true,
                        "condition", Map.of(
                                "routePatterns", List.of("/api/order/**"),
                                "contentTypes", List.of("application/json")),
                        "action", Map.of(
                                "mode", "TRANSLATE",
                                "namespaces", List.of("order"),
                                "mappingSetIds", List.of("order-status"),
                                "fieldMappings", List.of(Map.of(
                                        "selector", "data.status", "mappingSetId", "order-status")),
                                "fieldFormats", List.of(Map.of(
                                        "selector", "data.createdAt", "formatKey", "date.medium"))))))));

        // 5. 发布门禁：未审校译文时校验失败，批量审校后通过
        JsonNode reportBefore = data(admin(HttpMethod.POST, "/releases/validate", null));
        assertFalse(reportBefore.path("passed").asBoolean(), "未审校时发布校验应失败");
        assertTrue(reportBefore.path("errors").toString().contains("not reviewed"));

        List<Long> keyIds = List.of(summaryId, cancelId, detailId);
        assertSuccess(admin(HttpMethod.POST, "/keys/batch/review", Map.of("ids", keyIds, "locale", "en-US")));
        assertSuccess(admin(HttpMethod.POST, "/keys/batch/review", Map.of("ids", keyIds, "locale", "zh-CN")));
        JsonNode reportAfter = data(admin(HttpMethod.POST, "/releases/validate", null));
        assertTrue(reportAfter.path("passed").asBoolean(), "审校后发布校验应通过：" + reportAfter);

        // 5.1 草稿对比：生效版本为空时，列出草稿新增词条/映射集/规则
        JsonNode draftBefore = data(admin(HttpMethod.GET, "/releases/draft-diff", null));
        assertTrue(draftBefore.path("draft").asBoolean());
        assertTrue(draftBefore.path("addedKeys").toString().contains("order.items.summary"), draftBefore.toString());
        assertTrue(draftBefore.path("addedMappingSets").toString().contains("order-status"), draftBefore.toString());
        assertTrue(draftBefore.path("rulesChanged").asBoolean());

        // 5.2 发布审批：默认开启开关，未传审批单发布失败；编辑提交→管理员审批→管理员发布
        JsonNode missingApproval = admin(HttpMethod.POST, "/releases/publish?note=no-approval", null);
        assertFalse(missingApproval.path("success").asBoolean(), "开启审批后未传审批单应失败");
        JsonNode approval1 = data(adminAs(editorToken, HttpMethod.POST, "/releases/approvals?note=v1-approval", null));
        long approval1Id = approval1.path("id").asLong();
        assertEquals("PENDING", approval1.path("status").asText());
        JsonNode editorApprove = adminAs(editorToken, HttpMethod.POST,
                "/releases/approvals/" + approval1Id + "/approve", null);
        assertFalse(editorApprove.path("success").asBoolean(), "编辑无审批权限");
        assertEquals("4003", editorApprove.path("code").asText());
        JsonNode approved1 = data(admin(HttpMethod.POST,
                "/releases/approvals/" + approval1Id + "/approve?note=ok", null));
        assertEquals("APPROVED", approved1.path("status").asText());

        // 6. 发布 v1 并验证分发接口（pointer → manifest → blob）
        JsonNode release1 = data(admin(HttpMethod.POST,
                "/releases/publish?note=e2e-v1&approvalId=" + approval1Id, null));
        assertEquals(1, release1.path("version").asInt());
        JsonNode draftAfterPublish = data(admin(HttpMethod.GET, "/releases/draft-diff", null));
        assertTrue(draftAfterPublish.path("addedKeys").isEmpty(), draftAfterPublish.toString());
        assertTrue(draftAfterPublish.path("removedKeys").isEmpty(), draftAfterPublish.toString());
        assertTrue(draftAfterPublish.path("translationChanges").isEmpty(), draftAfterPublish.toString());
        assertFalse(draftAfterPublish.path("rulesChanged").asBoolean());

        JsonNode pointer = distributionJson("/inner/v1/distribution/pointer");
        assertEquals(1, pointer.path("activeVersion").asInt());
        assertFalse(pointer.path("emergencyDisabled").asBoolean());

        JsonNode manifest1 = distributionJson("/inner/v1/distribution/manifests/1");
        assertEquals(1, manifest1.path("version").asInt());
        assertTrue(manifest1.path("shards").isArray() && manifest1.path("shards").size() > 0);
        assertTrue(manifest1.path("locales").toString().contains("en-US"));
        assertTrue(manifest1.path("namespaces").toString().contains("order"));
        fetchAndCheckBlobs(manifest1, "Cancel order", "取消订单");

        // 7. 启动数据面（复用组件运行时，进程内独立 Spring 上下文），拉取快照并转换
        ConfigurableApplicationContext sidecar = startSidecar(consoleUrl);
        try {
            int sidecarPort = sidecarPort(sidecar);
            String sidecarUrl = "http://127.0.0.1:" + sidecarPort;
            // 停用定时轮询，测试内显式触发同步，保证断言确定性
            sidecar.getBean(ISnapshotCase.class).refresh();

            // 内部接口令牌：未携带令牌返回 401，携带后正常
            HttpResponse<String> noTokenStatus = httpClient.send(
                    HttpRequest.newBuilder(URI.create(sidecarUrl + "/inner/v1/status")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(401, noTokenStatus.statusCode(), "未带令牌访问 /status 应 401");
            HttpResponse<byte[]> noTokenTransform = httpClient.send(
                    HttpRequest.newBuilder(URI.create(sidecarUrl + "/inner/v1/transform"))
                            .header("Content-Type", "application/json")
                            .header("X-I18n-Route", "/api/order/detail")
                            .header("X-I18n-Resp-Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "{\"a\":\"$i18n{order.action.cancel}\"}", StandardCharsets.UTF_8))
                            .build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(401, noTokenTransform.statusCode(), "未带令牌访问 /transform 应 401");

            JsonNode status = readJson(rawGetWithHeader(sidecarUrl + "/inner/v1/status", "X-Internal-Token", INTERNAL_TOKEN));
            assertTrue(status.path("ready").asBoolean(), "数据面快照未就绪：" + status);
            assertEquals(1, status.path("version").asInt());
            int expectedPreload = 0;
            for (JsonNode shard : manifest1.path("shards")) {
                if ("order".equals(shard.path("namespace").asText())
                        && "en-US".equals(shard.path("locale").asText())) {
                    expectedPreload++;
                }
            }
            assertTrue(expectedPreload > 0, "清单缺少 order/en-US 分片：" + manifest1);
            assertEquals(expectedPreload, status.path("loadedShardCount").asInt(),
                    "启动预热应按配置加载对应分片：" + status);

            TransformResult en = transform(sidecarUrl, "en-US", false);
            assertEquals("hit", en.verdict);
            assertEquals(1, en.version);
            assertTrue(en.body.contains("\"summary\":\"3 items\""), en.body);
            assertTrue(en.body.contains("\"status\":\"Paid\""), en.body);
            assertTrue(en.body.contains("Dec 22, 2026"), en.body);
            assertTrue(en.body.contains("Cancel order"), en.body);

            TransformResult zh = transform(sidecarUrl, "zh-CN", false);
            assertEquals("hit", zh.verdict);
            assertTrue(zh.body.contains("取消订单"), zh.body);
            assertTrue(zh.body.contains("共 3 件商品"), zh.body);
            assertTrue(zh.body.contains("已支付"), zh.body);

            // 8. 热更新：修改译文 → 审校 → 草稿对比可见变化 → 审批定时发布 v2
            assertSuccess(admin(HttpMethod.PUT, "/keys/" + cancelId + "/translations/en-US",
                    Map.of("value", "Cancel order now", "format", "PLAIN")));
            assertSuccess(admin(HttpMethod.POST, "/keys/" + cancelId + "/translations/en-US/review", null));
            JsonNode draftChange = data(admin(HttpMethod.GET, "/releases/draft-diff", null));
            assertTrue(draftChange.path("translationChanges").toString().contains("Cancel order now"),
                    draftChange.toString());

            String publishAt = LocalDateTime.now().plusSeconds(2).withNano(0).toString();
            JsonNode approval2 = data(adminAs(editorToken, HttpMethod.POST,
                    "/releases/approvals?note=v2-scheduled&publishAt=" + publishAt, null));
            long approval2Id = approval2.path("id").asLong();
            JsonNode approved2 = data(admin(HttpMethod.POST,
                    "/releases/approvals/" + approval2Id + "/approve?note=ok", null));
            assertEquals("SCHEDULED", approved2.path("scheduleStatus").asText());

            int versionAfterSchedule = 0;
            for (int i = 0; i < 20; i++) {
                JsonNode p = data(admin(HttpMethod.GET, "/pointer", null));
                versionAfterSchedule = p.path("activeVersion").asInt();
                if (versionAfterSchedule == 2) {
                    break;
                }
                Thread.sleep(500);
            }
            assertEquals(2, versionAfterSchedule, "定时发布未在预期时间内执行");
            JsonNode release2 = data(admin(HttpMethod.GET, "/releases/2", null));
            assertEquals(2, release2.path("version").asInt());

            JsonNode diff = data(admin(HttpMethod.GET, "/releases/diff?from=1&to=2", null));
            assertTrue(diff.toString().contains("Cancel order now"), diff.toString());

            sidecar.getBean(ISnapshotCase.class).refresh();
            TransformResult enV2 = transform(sidecarUrl, "en-US", false);
            assertEquals(2, enV2.version);
            assertTrue(enV2.body.contains("Cancel order now"), enV2.body);

            // 9. 回滚到 v1（记录回滚原因）
            assertSuccess(admin(HttpMethod.POST, "/releases/1/rollback?reason=e2e-rollback", null));
            sidecar.getBean(ISnapshotCase.class).refresh();
            TransformResult enRollback = transform(sidecarUrl, "en-US", false);
            assertEquals(1, enRollback.version);
            assertTrue(enRollback.body.contains("Cancel order"), enRollback.body);
            assertFalse(enRollback.body.contains("Cancel order now"), enRollback.body);

            // 10. 应急总闸：原因必填、到期时间落库、开启后统一按 en-US 渲染且不泄露原始标记
            JsonNode noReason = admin(HttpMethod.POST, "/pointer/emergency-disable", null);
            assertFalse(noReason.path("success").asBoolean(), "应急开启必须填写原因");
            assertSuccess(admin(HttpMethod.POST,
                    "/pointer/emergency-disable?reason=e2e-drill&until=2099-01-01T00:00:00", null));

            JsonNode pointerEmergency = data(admin(HttpMethod.GET, "/pointer", null));
            assertTrue(pointerEmergency.path("emergencyDisabled").asBoolean());
            assertEquals("e2e-drill", pointerEmergency.path("emergencyReason").asText());
            assertFalse(pointerEmergency.path("emergencyUntil").isNull());

            sidecar.getBean(ISnapshotCase.class).refresh();
            TransformResult emergencyZh = transform(sidecarUrl, "zh-CN", false);
            assertEquals("en-US", emergencyZh.locale);
            assertTrue(emergencyZh.body.contains("Cancel order"), emergencyZh.body);
            assertFalse(emergencyZh.body.contains("取消订单"), emergencyZh.body);
            assertFalse(emergencyZh.body.contains("$i18n{"), emergencyZh.body);

            assertSuccess(admin(HttpMethod.POST, "/pointer/emergency-enable", null));
            sidecar.getBean(ISnapshotCase.class).refresh();
            TransformResult restored = transform(sidecarUrl, "zh-CN", false);
            assertTrue(restored.body.contains("取消订单"), restored.body);

            // 10.1 应急总闸到期自动恢复：until 到点后由控制台维护任务自动关闭总闸
            String untilAuto = LocalDateTime.now().plusSeconds(2).withNano(0).toString();
            assertSuccess(admin(HttpMethod.POST,
                    "/pointer/emergency-disable?reason=e2e-auto&until=" + untilAuto, null));
            sidecar.getBean(ISnapshotCase.class).refresh();
            assertEquals("en-US", transform(sidecarUrl, "zh-CN", false).locale);
            boolean autoRecovered = false;
            for (int i = 0; i < 20; i++) {
                JsonNode p = data(admin(HttpMethod.GET, "/pointer", null));
                if (!p.path("emergencyDisabled").asBoolean()) {
                    autoRecovered = true;
                    break;
                }
                Thread.sleep(500);
            }
            assertTrue(autoRecovered, "应急总闸未在到期后自动恢复");
            sidecar.getBean(ISnapshotCase.class).refresh();
            assertTrue(transform(sidecarUrl, "zh-CN", false).body.contains("取消订单"));

            // 11. 审计记录覆盖发布、回滚、审批、定时发布与应急操作
            JsonNode audits = data(admin(HttpMethod.GET, "/audits?limit=100", null));
            String auditText = audits.toString();
            assertTrue(auditText.contains("PUBLISH"), auditText);
            assertTrue(auditText.contains("ROLLBACK"), auditText);
            assertTrue(auditText.contains("e2e-rollback"), auditText);
            assertTrue(auditText.contains("EMERGENCY_DISABLE"), auditText);
            assertTrue(auditText.contains("EMERGENCY_AUTO_ENABLE"), auditText);
            assertTrue(auditText.contains("APPROVAL_APPROVE"), auditText);
            assertTrue(auditText.contains("e2e-drill"), auditText);
        } finally {
            sidecar.close();
        }

        // 12. 角色权限：译员可查看词条，不能改规则或操作应急总闸
        assertSuccess(adminAs(translatorToken, HttpMethod.GET, "/keys?namespace=order", null));
        JsonNode deniedRule = adminAs(translatorToken, HttpMethod.PUT, "/rules", Map.of(
                "scope", "default", "rules", List.of(Map.of("name", "denied"))));
        assertFalse(deniedRule.path("success").asBoolean());
        assertEquals("4003", deniedRule.path("code").asText());
        JsonNode deniedEmergency = adminAs(translatorToken, HttpMethod.POST,
                "/pointer/emergency-disable?reason=x", null);
        assertFalse(deniedEmergency.path("success").asBoolean());
        assertEquals("4003", deniedEmergency.path("code").asText());

        // 13. 多作用域（PM-7）：创建 brand-a，独立审批发布；default 指针与版本不受影响
        JsonNode brandScope = data(admin(HttpMethod.PUT, "/scopes", Map.of(
                "scope", "brand-a", "name", "品牌A", "defaultLocale", "zh-CN",
                "description", "e2e 独立品牌", "enabled", true)));
        assertEquals("brand-a", brandScope.path("scope").asText());
        JsonNode brandPointerInit = data(admin(HttpMethod.GET, "/pointer?scope=brand-a", null));
        assertEquals(0, brandPointerInit.path("activeVersion").asInt());
        JsonNode brandApproval = data(adminAs(editorToken, HttpMethod.POST,
                "/releases/approvals?scope=brand-a&note=brand-v1", null));
        long brandApprovalId = brandApproval.path("id").asLong();
        assertEquals("brand-a", brandApproval.path("scope").asText());
        assertSuccess(admin(HttpMethod.POST,
                "/releases/approvals/" + brandApprovalId + "/approve?note=ok-brand", null));
        JsonNode brandRelease = data(admin(HttpMethod.POST,
                "/releases/publish?scope=brand-a&note=brand-v1&approvalId=" + brandApprovalId, null));
        assertEquals(3, brandRelease.path("version").asInt());
        assertEquals(3, data(admin(HttpMethod.GET, "/pointer?scope=brand-a", null)).path("activeVersion").asInt());
        assertEquals(1, data(admin(HttpMethod.GET, "/pointer?scope=default", null)).path("activeVersion").asInt());
        assertFalse(data(admin(HttpMethod.GET, "/releases?scope=default", null)).toString().contains("\"version\":3"));
        assertTrue(data(admin(HttpMethod.GET, "/releases?scope=brand-a", null)).toString().contains("\"version\":3"));
        // default 独立回滚到 v2，brand-a 指针仍为 v3
        assertSuccess(admin(HttpMethod.POST, "/releases/2/rollback?reason=e2e-default-v2", null));
        assertEquals(2, data(admin(HttpMethod.GET, "/pointer?scope=default", null)).path("activeVersion").asInt());
        assertEquals(3, data(admin(HttpMethod.GET, "/pointer?scope=brand-a", null)).path("activeVersion").asInt());

        // 14. 翻译协作（PM-6）：术语库、术语优先校验、翻译记忆、机翻占位、审校任务
        JsonNode glossarySaved = data(admin(HttpMethod.PUT, "/collab/glossary", Map.of(
                "namespace", "order", "sourceTerm", "取消订单", "locale", "en-US",
                "targetTerm", "Cancel order", "preferred", true, "description", "e2e 术语")));
        long glossaryId = glossarySaved.path("id").asLong();
        assertTrue(glossaryId > 0);
        assertTrue(data(admin(HttpMethod.GET, "/collab/glossary?namespace=order", null)).toString().contains("取消订单"));
        JsonNode validateWithGoodTerm = data(admin(HttpMethod.POST, "/releases/validate", null));
        assertTrue(validateWithGoodTerm.path("passed").asBoolean(), validateWithGoodTerm.toString());
        JsonNode badTerm = data(admin(HttpMethod.PUT, "/collab/glossary", Map.of(
                "namespace", "order", "sourceTerm", "取消订单", "locale", "en-US",
                "targetTerm", "Abort Order", "preferred", true)));
        JsonNode validateBadTerm = admin(HttpMethod.POST, "/releases/validate", null);
        assertFalse(validateBadTerm.path("data").path("passed").asBoolean(), "术语不一致应导致校验失败");
        assertTrue(validateBadTerm.path("data").path("errors").toString().contains("术语校验失败"),
                validateBadTerm.toString());
        assertSuccess(admin(HttpMethod.DELETE, "/collab/glossary/" + badTerm.path("id").asLong(), null));
        JsonNode memory = data(admin(HttpMethod.GET,
                "/collab/memory?text=取消订单&sourceLocale=zh-CN&targetLocale=en-US", null));
        assertTrue(memory.toString().contains("order.action.cancel"), memory.toString());
        assertTrue(memory.toString().contains("Cancel order now"), memory.toString());
        JsonNode mtDenied = admin(HttpMethod.POST, "/collab/mt", Map.of(
                "sourceLocale", "zh-CN", "targetLocale", "en-US", "texts", List.of("取消订单")));
        assertFalse(mtDenied.path("success").asBoolean());
        assertTrue(mtDenied.path("info").asText().contains("未配置机翻接口"), mtDenied.toString());
        JsonNode task = data(admin(HttpMethod.POST, "/collab/review-tasks", Map.of(
                "title", "审校订单文案", "namespace", "order", "locale", "en-US",
                "assignee", "translator_e2e", "note", "e2e 任务",
                "keyIds", List.of(cancelId))));
        long taskId = task.path("id").asLong();
        assertEquals("PENDING", task.path("status").asText());
        JsonNode completed = data(adminAs(translatorToken, HttpMethod.POST,
                "/collab/review-tasks/" + taskId + "/complete", null));
        assertEquals("DONE", completed.path("status").asText());
        JsonNode stats = data(admin(HttpMethod.GET, "/collab/review-tasks/stats", null));
        assertTrue(stats.path("total").asLong() >= 1);
        assertTrue(stats.path("byStatus").path("DONE").asLong() >= 1, stats.toString());

        // 15. 使用侧 key 常量导出（PM-8）
        String tsConstants = rawGetWithToken(consoleUrl + "/api/v1/admin/keys/constants?format=ts", adminToken);
        assertTrue(tsConstants.contains("ORDER_ACTION_CANCEL") && tsConstants.contains("'order.action.cancel'"), tsConstants);
        String javaConstants = rawGetWithToken(consoleUrl + "/api/v1/admin/keys/constants?format=java", adminToken);
        assertTrue(javaConstants.contains("public final class I18nKeys")
                && javaConstants.contains("ORDER_ACTION_CANCEL = \"order.action.cancel\""), javaConstants);
        String jsonConstants = rawGetWithToken(consoleUrl + "/api/v1/admin/keys/constants?format=json", adminToken);
        assertTrue(jsonConstants.contains("ORDER_ACTION_CANCEL") && jsonConstants.contains("order.action.cancel"), jsonConstants);
    }

    // ==================== 辅助方法 ====================

    private void cleanDemoSeed() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            for (String table : List.of("i18n_translation", "i18n_key", "i18n_mapping_entry", "i18n_mapping_set",
                    "i18n_rule", "i18n_namespace", "i18n_simulate_sample", "i18n_glossary", "i18n_missing_key_stat")) {
                statement.executeUpdate("delete from " + table);
            }
        }
    }

    private void disableCaptcha() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "update sys_config set config_value='false' where config_key='sys.account.captchaEnabled'");
        }
        configService.resetConfigCache();
    }

    private void createUser(String username, long roleId, String nickName) throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "insert into sys_user (user_name, nick_name, user_type, email, phonenumber, sex, avatar,"
                            + " password, status, del_flag, pwd_update_date, create_by, create_time, remark)"
                            + " select '" + username + "', '" + nickName + "', user_type, email, phonenumber,"
                            + " sex, avatar, password, '0', '0', now(), 'admin', now(), 'e2e'"
                            + " from sys_user where user_name='admin'");
            statement.executeUpdate(
                    "insert into sys_user_role (user_id, role_id)"
                            + " select user_id, " + roleId + " from sys_user where user_name='" + username + "'");
        }
    }

    private String login(String username, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("username", username, "password", password));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> response = rawRestTemplate.postForEntity(
                "http://127.0.0.1:" + consolePort + "/login",
                new HttpEntity<>(body, headers), String.class);
        JsonNode root = readJson(response.getBody());
        String token = root.path("token").asText("");
        assertFalse(token.isBlank(), "登录失败：" + response.getBody());
        return token;
    }

    private long createKey(String module, String name, String zh, String en, String format) throws Exception {
        JsonNode saved = data(admin(HttpMethod.POST, "/keys", Map.of(
                "namespace", "order",
                "module", module,
                "name", name,
                "keyType", "UI",
                "translations", List.of(
                        Map.of("locale", "zh-CN", "value", zh, "format", format),
                        Map.of("locale", "en-US", "value", en, "format", format)))));
        long id = saved.path("id").asLong();
        assertTrue(id > 0);
        assertEquals("order." + module + "." + name, saved.path("fullKey").asText());
        return id;
    }

    private JsonNode admin(HttpMethod method, String path, Object body) {
        return adminAs(adminToken, method, path, body);
    }

    private JsonNode adminAs(String token, HttpMethod method, String path, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (token != null) {
            headers.setBearerAuth(token);
        }
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/admin" + path, method, entity, String.class);
        assertNotNull(response.getBody(), "响应体为空：" + path);
        try {
            return objectMapper.readTree(response.getBody());
        } catch (Exception e) {
            throw new IllegalStateException("解析响应失败：" + response.getBody(), e);
        }
    }

    private JsonNode data(JsonNode response) {
        assertSuccess(response);
        return response.path("data");
    }

    private void assertSuccess(JsonNode response) {
        assertTrue(response.path("success").asBoolean(), "接口调用失败：" + response);
        assertEquals("0000", response.path("code").asText(), "接口返回码异常：" + response);
    }

    private String rawGet(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), "GET " + url + " -> " + response.body());
        return response.body();
    }

    private String rawGetWithHeader(String url, String headerName, String headerValue) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header(headerName, headerValue)
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), "GET " + url + " -> " + response.body());
        return response.body();
    }

    private String rawGetWithToken(String url, String token) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), "GET " + url + " -> " + response.body());
        return response.body();
    }

    private byte[] distributionBytes(String pathAndQuery) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + consolePort + pathAndQuery))
                .header("X-Internal-Token", INTERNAL_TOKEN)
                .GET()
                .build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, response.statusCode(), "分发接口返回异常：" + pathAndQuery);
        return response.body();
    }

    private JsonNode distributionJson(String pathAndQuery) throws Exception {
        return objectMapper.readTree(new String(distributionBytes(pathAndQuery), StandardCharsets.UTF_8));
    }

    private void fetchAndCheckBlobs(JsonNode manifest, String... expectedTexts) throws Exception {
        StringBuilder all = new StringBuilder();
        for (JsonNode shard : manifest.path("shards")) {
            String sha256 = shard.path("sha256").asText();
            byte[] gz = distributionBytes("/inner/v1/distribution/blobs/" + sha256);
            all.append(gunzip(gz));
        }
        String text = all.toString();
        for (String expected : expectedTexts) {
            assertTrue(text.contains(expected), "分片内容缺少：" + expected);
        }
    }

    private static String gunzip(byte[] gz) throws IOException {
        try (java.util.zip.GZIPInputStream in =
                     new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(gz))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private ConfigurableApplicationContext startSidecar(String consoleUrl) {
        return new SpringApplicationBuilder(SidecarTestApp.class)
                .web(WebApplicationType.SERVLET)
                .bannerMode(org.springframework.boot.Banner.Mode.OFF)
                .run(
                        "--server.port=0",
                        "--spring.application.name=wrench-i18n-sidecar-e2e",
                        "--spring.flyway.enabled=false",
                        "--spring.profiles.active=e2e",
                        "--management.endpoints.web.exposure.include=health",
                        "--wrench.i18n.sidecar.instance-id=e2e",
                        "--wrench.i18n.sidecar.data-dir=" + SIDECAR_DATA_DIR,
                        "--wrench.i18n.sidecar.internal-token=" + INTERNAL_TOKEN,
                        "--wrench.i18n.sidecar.distribution.base-url=" + consoleUrl,
                        "--wrench.i18n.sidecar.distribution.connect-timeout-ms=1000",
                        "--wrench.i18n.sidecar.distribution.read-timeout-ms=5000",
                        "--wrench.i18n.sidecar.index.preload-namespaces=order",
                        "--wrench.i18n.sidecar.index.preload-locales=en-US",
                        "--wrench.i18n.sidecar.poll.enabled=false",
                        "--wrench.i18n.sidecar.missing-report.enabled=false",
                        "--wrench.i18n.sidecar.proxy.enabled=false",
                        "--wrench.i18n.sidecar.transform.default-locale=zh-CN",
                        "--wrench.i18n.sidecar.transform.emergency-locale=en-US");
    }

    private static int sidecarPort(ConfigurableApplicationContext context) {
        return ((org.springframework.boot.web.context.WebServerApplicationContext) context)
                .getWebServer().getPort();
    }

    private TransformResult transform(String sidecarUrl, String acceptLanguage, boolean optOut) throws Exception {
        String body = "{\"data\":{\"status\":\"PAID\",\"summary\":\"$i18n{order.items.summary; n=3}\","
                + "\"createdAt\":\"2026-12-22T09:30:00+08:00\","
                + "\"buttons\":[\"$i18n{order.action.cancel}\",\"$i18n{order.action.detail}\"]}}";
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(sidecarUrl + "/inner/v1/transform"))
                .header("Content-Type", "application/json")
                .header("X-Internal-Token", INTERNAL_TOKEN)
                .header("X-I18n-Route", "/api/order/detail")
                .header("X-I18n-Resp-Content-Type", "application/json")
                .header("Accept-Language", acceptLanguage)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        if (optOut) {
            builder.header("X-I18n", "off");
        }
        HttpResponse<byte[]> response = httpClient.send(builder.build(),
                HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, response.statusCode());
        TransformResult result = new TransformResult();
        result.verdict = response.headers().firstValue("X-I18n-Verdict").orElse("");
        result.locale = response.headers().firstValue("X-I18n-Locale").orElse("");
        result.version = Integer.parseInt(response.headers().firstValue("X-I18n-Version").orElse("0"));
        result.body = new String(response.body(), StandardCharsets.UTF_8);
        return result;
    }

    private JsonNode readJson(String text) throws Exception {
        return objectMapper.readTree(text);
    }

    private static String tempDir(String prefix) {
        try {
            Path dir = Files.createTempDirectory(prefix);
            dir.toFile().deleteOnExit();
            return dir.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final class TransformResult {
        String verdict;
        String locale;
        int version;
        String body;
    }

    /**
     * 进程内数据面上下文：扫描范围与 sidecar-app 保持一致，仅用于 E2E 验证。
     */
    @SpringBootApplication(
            scanBasePackages = {
                    "vip.changpeng.myi18n.trigger.http.inner",
                    "vip.changpeng.myi18n.trigger.http.common",
                    "vip.changpeng.myi18n.trigger.job",
                    "vip.changpeng.myi18n.cases.runtime",
                    "vip.changpeng.myi18n.domain.runtime",
                    "vip.changpeng.myi18n.domain.shared",
                    "vip.changpeng.myi18n.infrastructure.adapter.port.runtime",
                    "vip.changpeng.myi18n.infrastructure.adapter.repository.runtime",
                    "vip.changpeng.myi18n.infrastructure.gateway.runtime",
                    "vip.changpeng.myi18n.infrastructure.config"
            },
            excludeName = {
                    "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
                    "org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration",
                    "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration",
                    "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration",
                    "org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration",
                    "com.alibaba.druid.spring.boot3.autoconfigure.DruidDataSourceAutoConfigure",
                    "org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration",
                    "org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration",
                    "org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration",
                    "org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration",
                    "org.springframework.boot.actuate.autoconfigure.security.servlet.ManagementWebSecurityAutoConfiguration"
            })
    @EnableScheduling
    static class SidecarTestApp {
    }
}
