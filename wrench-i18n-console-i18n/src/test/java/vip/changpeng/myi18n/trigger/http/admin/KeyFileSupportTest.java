package vip.changpeng.myi18n.trigger.http.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import vip.changpeng.myi18n.api.dto.admin.KeyResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.KeySaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationResponseDTO;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyFileSupportTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private KeyResponseDTO sampleKey() {
        return KeyResponseDTO.builder()
                .namespace("order")
                .module("action")
                .name("cancel")
                .keyType("UI")
                .description("描述,含\"引号\"")
                .maxLength(50)
                .translations(List.of(
                        TranslationResponseDTO.builder()
                                .locale("en-US").value("Cancel, \"now\"").format("PLAIN").source("HUMAN").build(),
                        TranslationResponseDTO.builder()
                                .locale("zh-CN").value("取消\n订单").format("PLAIN").source("HUMAN").build()))
                .build();
    }

    @Test
    void csvRoundTripPreservesValues() {
        byte[] csv = KeyFileSupport.toCsv(List.of(sampleKey()));
        List<KeySaveRequestDTO> parsed = KeyFileSupport.parse(csv, "keys.csv", objectMapper);
        assertEquals(1, parsed.size());
        KeySaveRequestDTO key = parsed.get(0);
        assertEquals("order", key.getNamespace());
        assertEquals("action", key.getModule());
        assertEquals("cancel", key.getName());
        assertEquals("描述,含\"引号\"", key.getDescription());
        assertEquals(2, key.getTranslations().size());
        assertEquals("Cancel, \"now\"", key.getTranslations().get(0).getValue());
        assertEquals("取消\n订单", key.getTranslations().get(1).getValue());
    }

    @Test
    void jsonRoundTripPreservesTranslations() {
        byte[] json = KeyFileSupport.toJson(List.of(sampleKey()), objectMapper);
        List<KeySaveRequestDTO> parsed = KeyFileSupport.parse(json, "keys.json", objectMapper);
        assertEquals(1, parsed.size());
        assertEquals(2, parsed.get(0).getTranslations().size());
        assertEquals("Cancel, \"now\"", parsed.get(0).getTranslations().get(0).getValue());
    }

    @Test
    void jsonWrapperObjectIsAccepted() {
        String wrapper = "{\"keys\":[{\"namespace\":\"web\",\"module\":\"btn\",\"name\":\"ok\","
                + "\"translations\":[{\"locale\":\"en-US\",\"value\":\"OK\"}]}]}";
        List<KeySaveRequestDTO> parsed = KeyFileSupport.parse(wrapper.getBytes(StandardCharsets.UTF_8),
                "keys.json", objectMapper);
        assertEquals(1, parsed.size());
        assertNotNull(parsed.get(0).getTranslations());
        assertTrue(parsed.get(0).getTranslations().get(0).getValue().equals("OK"));
    }
}
