package vip.changpeng.myi18n.trigger.http.admin;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import vip.changpeng.myi18n.api.dto.admin.KeyResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.KeySaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationResponseDTO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 词条导入导出文件编解码：CSV（一行一条译文）与 JSON（一个词条一块）。
 */
public final class KeyFileSupport {

    private static final String CSV_HEADER =
            "namespace,module,name,keyType,description,context,maxLength,locale,value,format,source";

    private KeyFileSupport() {
    }

    public static List<KeySaveRequestDTO> parse(byte[] bytes, String filename, ObjectMapper objectMapper) {
        if (bytes == null || bytes.length == 0) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "导入文件为空");
        }
        String text = new String(bytes, StandardCharsets.UTF_8);
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        String name = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        String trimmed = text.trim();
        if (name.endsWith(".json") || trimmed.startsWith("[") || trimmed.startsWith("{")) {
            return parseJson(trimmed, objectMapper);
        }
        return parseCsv(text);
    }

    public static byte[] toJson(List<KeyResponseDTO> keys, ObjectMapper objectMapper) {
        List<KeySaveRequestDTO> payload = new ArrayList<>();
        for (KeyResponseDTO key : keys) {
            payload.add(toSaveRequest(key));
        }
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                    .without(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                    .writeValueAsBytes(payload);
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "导出 JSON 失败: " + e.getMessage());
        }
    }

    public static byte[] toCsv(List<KeyResponseDTO> keys) {
        StringBuilder sb = new StringBuilder("\uFEFF").append(CSV_HEADER).append("\r\n");
        for (KeyResponseDTO key : keys) {
            List<TranslationResponseDTO> translations = key.getTranslations();
            if (translations == null || translations.isEmpty()) {
                appendRow(sb, key, null);
            } else {
                for (TranslationResponseDTO t : translations) {
                    appendRow(sb, key, t);
                }
            }
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void appendRow(StringBuilder sb, KeyResponseDTO key, TranslationResponseDTO t) {
        sb.append(csv(key.getNamespace())).append(',')
                .append(csv(key.getModule())).append(',')
                .append(csv(key.getName())).append(',')
                .append(csv(key.getKeyType())).append(',')
                .append(csv(key.getDescription())).append(',')
                .append(csv(key.getContext())).append(',')
                .append(key.getMaxLength() == null ? "" : key.getMaxLength()).append(',')
                .append(csv(t == null ? null : t.getLocale())).append(',')
                .append(csv(t == null ? null : t.getValue())).append(',')
                .append(csv(t == null ? null : t.getFormat())).append(',')
                .append(csv(t == null ? null : t.getSource())).append("\r\n");
    }


    /** 生成使用侧 key 常量：ts（默认）/ java / json */
    public static byte[] toConstants(List<KeyResponseDTO> keys, String format, ObjectMapper objectMapper) {
        List<KeyResponseDTO> active = new ArrayList<>();
        if (keys != null) {
            for (KeyResponseDTO key : keys) {
                if (key != null && key.getFullKey() != null
                        && (key.getLifecycle() == null || "ACTIVE".equalsIgnoreCase(key.getLifecycle()))) {
                    active.add(key);
                }
            }
        }
        String fmt = format == null ? "ts" : format.trim().toLowerCase(Locale.ROOT);
        if ("json".equals(fmt)) {
            Map<String, String> mapping = new LinkedHashMap<>();
            for (KeyResponseDTO key : active) {
                mapping.put(identifier(key.getFullKey(), mapping), key.getFullKey());
            }
            try {
                return objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsBytes(mapping);
            } catch (Exception e) {
                throw new AppException(ResponseCode.SYSTEM_ERROR, "生成常量 JSON 失败: " + e.getMessage());
            }
        }
        if ("java".equals(fmt)) {
            Map<String, String> mapping = new LinkedHashMap<>();
            StringBuilder sb = new StringBuilder();
            sb.append("public final class I18nKeys {\n\n    private I18nKeys() {\n    }\n\n");
            for (KeyResponseDTO key : active) {
                sb.append("    public static final String ").append(identifier(key.getFullKey(), mapping))
                        .append(" = \"").append(escapeJava(key.getFullKey())).append("\";\n");
            }
            sb.append("}\n");
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }
        Map<String, String> mapping = new LinkedHashMap<>();
        StringBuilder sb = new StringBuilder();
        sb.append("export const I18N_KEYS = {\n");
        for (KeyResponseDTO key : active) {
            sb.append("  ").append(identifier(key.getFullKey(), mapping)).append(": '")
                    .append(key.getFullKey().replace("\\", "\\\\").replace("'", "\\'")).append("',\n");
        }
        sb.append("} as const\n\nexport type I18nKey = typeof I18N_KEYS[keyof typeof I18N_KEYS]\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String identifier(String fullKey, Map<String, String> used) {
        String base = fullKey.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (base.isEmpty() || Character.isDigit(base.charAt(0))) {
            base = "K_" + base;
        }
        String candidate = base;
        int suffix = 2;
        while (used.containsValue(candidate) || used.containsKey(candidate)) {
            candidate = base + "_" + suffix++;
        }
        used.put(candidate, fullKey);
        return candidate;
    }

    private static String escapeJava(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static KeySaveRequestDTO toSaveRequest(KeyResponseDTO key) {
        List<TranslationDTO> translations = new ArrayList<>();
        if (key.getTranslations() != null) {
            for (TranslationResponseDTO t : key.getTranslations()) {
                translations.add(TranslationDTO.builder()
                        .locale(t.getLocale())
                        .value(t.getValue())
                        .format(t.getFormat())
                        .source(t.getSource())
                        .build());
            }
        }
        return KeySaveRequestDTO.builder()
                .namespace(key.getNamespace())
                .module(key.getModule())
                .name(key.getName())
                .keyType(key.getKeyType())
                .description(key.getDescription())
                .context(key.getContext())
                .maxLength(key.getMaxLength())
                .translations(translations)
                .build();
    }

    private static List<KeySaveRequestDTO> parseJson(String text, ObjectMapper objectMapper) {
        try {
            JsonNode root = objectMapper.readTree(text);
            List<KeySaveRequestDTO> list = new ArrayList<>();
            if (root.isArray()) {
                list.addAll(objectMapper.convertValue(root, new TypeReference<List<KeySaveRequestDTO>>() {
                }));
            } else if (root.isObject() && root.has("keys") && root.get("keys").isArray()) {
                list.addAll(objectMapper.convertValue(root.get("keys"),
                        new TypeReference<List<KeySaveRequestDTO>>() {
                        }));
            } else if (root.isObject()) {
                list.add(objectMapper.convertValue(root, KeySaveRequestDTO.class));
            }
            if (list.isEmpty()) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "JSON 中没有词条数据");
            }
            return list;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "JSON 解析失败: " + e.getMessage());
        }
    }

    private static List<KeySaveRequestDTO> parseCsv(String text) {
        List<List<String>> rows = parseRows(text);
        if (rows.isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "CSV 为空");
        }
        Map<String, Integer> columns = new LinkedHashMap<>();
        List<String> header = rows.get(0);
        for (int i = 0; i < header.size(); i++) {
            columns.put(header.get(i).trim().toLowerCase(Locale.ROOT), i);
        }
        if (!columns.containsKey("namespace") || !columns.containsKey("module") || !columns.containsKey("name")) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER,
                    "CSV 表头需包含 namespace,module,name（可参考导出模板）");
        }
        Map<String, KeySaveRequestDTO> grouped = new LinkedHashMap<>();
        for (int r = 1; r < rows.size(); r++) {
            List<String> row = rows.get(r);
            if (row.stream().allMatch(String::isBlank)) {
                continue;
            }
            String namespace = cell(row, columns, "namespace");
            String module = cell(row, columns, "module");
            String name = cell(row, columns, "name");
            if (namespace.isEmpty() || module.isEmpty() || name.isEmpty()) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "CSV 第 " + (r + 1) + " 行缺少 namespace/module/name");
            }
            String fullKey = namespace + "." + module + "." + name;
            KeySaveRequestDTO key = grouped.get(fullKey);
            if (key == null) {
                key = KeySaveRequestDTO.builder()
                        .namespace(namespace)
                        .module(module)
                        .name(name)
                        .keyType(emptyToNull(cell(row, columns, "keytype")))
                        .description(emptyToNull(cell(row, columns, "description")))
                        .context(emptyToNull(cell(row, columns, "context")))
                        .maxLength(parseInt(cell(row, columns, "maxlength")))
                        .translations(new ArrayList<>())
                        .build();
                grouped.put(fullKey, key);
            }
            String locale = cell(row, columns, "locale");
            if (!locale.isEmpty()) {
                key.getTranslations().add(TranslationDTO.builder()
                        .locale(locale)
                        .value(cell(row, columns, "value"))
                        .format(emptyToNull(cell(row, columns, "format")))
                        .source(emptyToNull(cell(row, columns, "source")))
                        .build());
            }
        }
        if (grouped.isEmpty()) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "CSV 中没有词条数据");
        }
        return new ArrayList<>(grouped.values());
    }

    private static List<List<String>> parseRows(String text) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        cell.append('"');
                        i++;
                    } else {
                        quoted = false;
                    }
                } else {
                    cell.append(c);
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                row.add(cell.toString());
                cell.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                row.add(cell.toString());
                cell.setLength(0);
                rows.add(row);
                row = new ArrayList<>();
            } else {
                cell.append(c);
            }
        }
        if (cell.length() > 0 || !row.isEmpty()) {
            row.add(cell.toString());
            rows.add(row);
        }
        return rows;
    }

    private static String cell(List<String> row, Map<String, Integer> columns, String name) {
        Integer idx = columns.get(name);
        if (idx == null || idx >= row.size()) {
            return "";
        }
        String value = row.get(idx);
        return value == null ? "" : value.trim();
    }

    private static String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private static Integer parseInt(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "maxLength 不是数字: " + value);
        }
    }

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
