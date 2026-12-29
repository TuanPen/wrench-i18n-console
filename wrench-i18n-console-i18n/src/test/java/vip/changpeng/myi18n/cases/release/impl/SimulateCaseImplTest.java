package vip.changpeng.myi18n.cases.release.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import vip.changpeng.myi18n.api.dto.inner.SimulateRequestDTO;
import vip.changpeng.myi18n.api.dto.inner.SimulateResultDTO;
import vip.changpeng.myi18n.types.exception.AppException;

import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulateCaseImplTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private SimulateCaseImpl caseWith(String url, long timeoutMs, int retries, long backoff) throws Exception {
        SimulateCaseImpl impl = new SimulateCaseImpl();
        set(impl, "sidecarUrl", url);
        set(impl, "timeoutMs", timeoutMs);
        set(impl, "connectTimeoutMs", 200L);
        set(impl, "maxRetries", retries);
        set(impl, "retryBackoffMs", backoff);
        set(impl, "objectMapper", new ObjectMapper());
        return impl;
    }

    private static void set(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void retriesOn5xxThenSucceeds() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/inner/v1/simulate", exchange -> {
            exchange.getRequestBody().readAllBytes();
            int n = hits.incrementAndGet();
            byte[] body = "{\"changed\":true,\"verdict\":\"hit\",\"body\":\"ok\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(n <= 2 ? 503 : 200, n <= 2 ? -1 : body.length);
            if (n > 2) {
                exchange.getResponseBody().write(body);
            }
            exchange.close();
        });
        server.start();
        SimulateCaseImpl impl = caseWith("http://127.0.0.1:" + server.getAddress().getPort(), 1000, 2, 10);

        SimulateResultDTO result = impl.simulate(SimulateRequestDTO.builder().body("{}").build());

        assertEquals("hit", result.getVerdict());
        assertEquals(3, hits.get());
    }

    @Test
    void doesNotRetryOn404() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/inner/v1/simulate", exchange -> {
            hits.incrementAndGet();
            exchange.getRequestBody().readAllBytes();
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.start();
        SimulateCaseImpl impl = caseWith("http://127.0.0.1:" + server.getAddress().getPort(), 1000, 2, 10);

        AppException error = assertThrows(AppException.class,
                () -> impl.simulate(SimulateRequestDTO.builder().body("{}").build()));

        assertEquals(1, hits.get());
        assertTrue(error.getMessage().contains("升级数据面"));
    }

    @Test
    void timeoutIsBoundedAndReportsTimeout() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/inner/v1/simulate", exchange -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.start();
        SimulateCaseImpl impl = caseWith("http://127.0.0.1:" + server.getAddress().getPort(), 120, 1, 10);

        long start = System.currentTimeMillis();
        AppException error = assertThrows(AppException.class,
                () -> impl.simulate(SimulateRequestDTO.builder().body("{}").build()));
        long elapsed = System.currentTimeMillis() - start;

        assertTrue(error.getMessage().contains("超时"));
        assertTrue(elapsed < 1500, "should not hang, elapsed=" + elapsed);
    }
}
