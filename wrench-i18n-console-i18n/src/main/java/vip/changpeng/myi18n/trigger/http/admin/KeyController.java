package vip.changpeng.myi18n.trigger.http.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vip.changpeng.myi18n.api.dto.admin.KeyBatchRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.KeyBatchResultDTO;
import vip.changpeng.myi18n.api.dto.admin.KeyImportResultDTO;
import vip.changpeng.myi18n.api.dto.admin.KeyResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.KeySaveRequestDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationUpsertRequestDTO;
import vip.changpeng.myi18n.cases.catalog.IKeyCase;
import vip.changpeng.myi18n.cases.release.IControlAuditCase;
import vip.changpeng.myi18n.types.common.Response;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/keys")
public class KeyController {

    @Resource
    private IKeyCase keyCase;
    @Resource
    private IControlAuditCase auditCase;
    @Resource
    private ObjectMapper objectMapper;

    @GetMapping
    @PreAuthorize("@ss.hasPermi('i18n:key:list')")
    public Response<List<KeyResponseDTO>> list(@RequestParam(required = false) String namespace) {
        return Response.ok(keyCase.list(namespace));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ss.hasPermi('i18n:key:list')")
    public Response<KeyResponseDTO> get(@PathVariable Long id) {
        return Response.ok(keyCase.get(id));
    }

    @PostMapping
    @PreAuthorize("@ss.hasPermi('i18n:key:edit')")
    public Response<KeyResponseDTO> save(@RequestBody @Valid KeySaveRequestDTO request,
                                         @RequestHeader(value = "X-Operator", required = false) String operator) {
        KeyResponseDTO result = keyCase.save(request, operator);
        auditCase.record("KEY", String.valueOf(result.getId()),
                request.getId() == null ? "CREATE" : "UPDATE", null, result, operator);
        return Response.ok(result);
    }

    @PutMapping("/{id}/translations/{locale}")
    @PreAuthorize("@ss.hasPermi('i18n:translation:edit')")
    public Response<KeyResponseDTO> upsertTranslation(@PathVariable Long id,
                                                      @PathVariable String locale,
                                                      @RequestBody @Valid TranslationUpsertRequestDTO request,
                                                      @RequestHeader(value = "X-Operator", required = false) String operator) {
        KeyResponseDTO result = keyCase.upsertTranslation(id, locale, request, operator);
        auditCase.record("TRANSLATION", id + ":" + locale, "UPSERT", null, request, operator);
        return Response.ok(result);
    }

    @PostMapping("/{id}/translations/{locale}/review")
    @PreAuthorize("@ss.hasPermi('i18n:translation:review')")
    public Response<KeyResponseDTO> review(@PathVariable Long id,
                                           @PathVariable String locale,
                                           @RequestHeader(value = "X-Operator", required = false) String operator) {
        KeyResponseDTO result = keyCase.review(id, locale, operator);
        auditCase.record("TRANSLATION", id + ":" + locale, "REVIEW", null, result, operator);
        return Response.ok(result);
    }

    @PostMapping("/{id}/deprecate")
    @PreAuthorize("@ss.hasPermi('i18n:key:edit')")
    public Response<KeyResponseDTO> deprecate(@PathVariable Long id,
                                              @RequestHeader(value = "X-Operator", required = false) String operator) {
        KeyResponseDTO result = keyCase.deprecate(id, operator);
        auditCase.record("KEY", String.valueOf(id), "DEPRECATE", null, result, operator);
        return Response.ok(result);
    }

    @GetMapping("/export")
    @PreAuthorize("@ss.hasPermi('i18n:key:list')")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String namespace,
                                         @RequestParam(required = false, defaultValue = "csv") String format) throws IOException {
        List<KeyResponseDTO> keys = keyCase.list(namespace);
        boolean json = "json".equalsIgnoreCase(format);
        byte[] bytes = json ? KeyFileSupport.toJson(keys, objectMapper) : KeyFileSupport.toCsv(keys);
        String filename = "i18n-keys-" + (namespace == null || namespace.isBlank() ? "all" : namespace)
                + (json ? ".json" : ".csv");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(json
                ? MediaType.APPLICATION_JSON
                : new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build());
        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    @GetMapping("/constants")
    @PreAuthorize("@ss.hasPermi('i18n:key:list')")
    public ResponseEntity<byte[]> constants(@RequestParam(required = false) String namespace,
                                            @RequestParam(required = false, defaultValue = "ts") String format) {
        List<KeyResponseDTO> keys = keyCase.list(namespace);
        byte[] bytes = KeyFileSupport.toConstants(keys, format, objectMapper);
        String fmt = format == null ? "ts" : format.trim().toLowerCase();
        String filename = "java".equals(fmt) ? "I18nKeys.java"
                : "json".equals(fmt) ? "i18n-keys-constants.json" : "i18nKeys.ts";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "plain", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build());
        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@ss.hasPermi('i18n:key:import')")
    public Response<KeyImportResultDTO> importKeys(@RequestParam("file") MultipartFile file,
                                                   @RequestParam(required = false, defaultValue = "false") boolean overwrite,
                                                   @RequestHeader(value = "X-Operator", required = false) String operator)
            throws IOException {
        List<KeySaveRequestDTO> keys = KeyFileSupport.parse(file.getBytes(), file.getOriginalFilename(), objectMapper);
        KeyImportResultDTO result = keyCase.importKeys(keys, overwrite, operator);
        auditCase.record("KEY_IMPORT", file.getOriginalFilename(), "IMPORT", null, result, operator);
        return Response.ok(result);
    }

    @PostMapping("/batch/review")
    @PreAuthorize("@ss.hasPermi('i18n:translation:review')")
    public Response<KeyBatchResultDTO> batchReview(@RequestBody KeyBatchRequestDTO request,
                                                   @RequestHeader(value = "X-Operator", required = false) String operator) {
        KeyBatchResultDTO result = keyCase.batchReview(request.getIds(), request.getLocale(), operator);
        auditCase.record("TRANSLATION", "batch", "BATCH_REVIEW", null, result, operator);
        return Response.ok(result);
    }

    @PostMapping("/batch/deprecate")
    @PreAuthorize("@ss.hasPermi('i18n:key:edit')")
    public Response<KeyBatchResultDTO> batchDeprecate(@RequestBody KeyBatchRequestDTO request,
                                                      @RequestHeader(value = "X-Operator", required = false) String operator) {
        KeyBatchResultDTO result = keyCase.batchDeprecate(request.getIds(), operator);
        auditCase.record("KEY", "batch", "BATCH_DEPRECATE", null, result, operator);
        return Response.ok(result);
    }

    @PostMapping("/batch/copy-translations")
    @PreAuthorize("@ss.hasPermi('i18n:translation:edit')")
    public Response<KeyBatchResultDTO> copyTranslations(@RequestBody KeyBatchRequestDTO request,
                                                        @RequestHeader(value = "X-Operator", required = false) String operator) {
        KeyBatchResultDTO result = keyCase.copyTranslations(request.getIds(), request.getFromLocale(),
                request.getToLocale(), operator);
        auditCase.record("TRANSLATION", "batch", "COPY_LOCALE", null, result, operator);
        return Response.ok(result);
    }
}
