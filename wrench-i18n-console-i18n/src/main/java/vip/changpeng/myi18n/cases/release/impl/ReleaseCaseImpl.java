package vip.changpeng.myi18n.cases.release.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.api.dto.admin.AuditResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.PointerResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseApprovalResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseDiffDTO;
import vip.changpeng.myi18n.api.dto.admin.ReleaseResponseDTO;
import vip.changpeng.myi18n.api.dto.admin.TranslationChangeDTO;
import vip.changpeng.myi18n.api.dto.admin.ValidationReportDTO;
import vip.changpeng.myi18n.cases.release.IReleaseCase;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.IKeyRepository;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.ILocaleRegistryRepository;
import vip.changpeng.myi18n.domain.catalog.adapter.repository.INamespaceRepository;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.KeyAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.LocaleRegistryAggregate;
import vip.changpeng.myi18n.domain.catalog.model.aggregate.NamespaceAggregate;
import vip.changpeng.myi18n.domain.catalog.model.entity.LocaleEntity;
import vip.changpeng.myi18n.domain.catalog.model.entity.TranslationEntity;
import vip.changpeng.myi18n.domain.catalog.model.valobj.TranslationFormatEnumVO;
import vip.changpeng.myi18n.domain.policy.adapter.repository.IMappingSetRepository;
import vip.changpeng.myi18n.domain.policy.adapter.repository.IRuleSetRepository;
import vip.changpeng.myi18n.domain.policy.model.aggregate.MappingSetAggregate;
import vip.changpeng.myi18n.domain.policy.model.aggregate.RuleSetAggregate;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotArtifactPort;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotCodecPort;
import vip.changpeng.myi18n.domain.release.adapter.repository.IActivePointerRepository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IAuditRepository;
import vip.changpeng.myi18n.domain.collab.adapter.repository.IGlossaryRepository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseApprovalRepository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseRepository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseScopeRepository;
import vip.changpeng.myi18n.domain.release.model.aggregate.ActivePointerAggregate;
import vip.changpeng.myi18n.domain.release.model.aggregate.ReleaseAggregate;
import vip.changpeng.myi18n.domain.release.model.entity.AuditRecordEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseApprovalEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseScopeEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateBackEntity;
import vip.changpeng.myi18n.domain.release.model.entity.ReleaseValidateCommandEntity;
import vip.changpeng.myi18n.domain.release.model.valobj.ArtifactRefVO;
import vip.changpeng.myi18n.domain.release.model.valobj.ShardRefVO;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotBuildResultVO;
import vip.changpeng.myi18n.domain.release.model.valobj.SnapshotManifestVO;
import vip.changpeng.myi18n.domain.release.service.IReleaseValidateService;
import vip.changpeng.myi18n.domain.release.service.ISnapshotBuildService;
import vip.changpeng.myi18n.domain.shared.model.valobj.LocaleTagVO;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@Service
public class ReleaseCaseImpl implements IReleaseCase {

    private static final String DEFAULT_OPERATOR = "admin";
    private static final String APPROVAL_PENDING = "PENDING";
    private static final String APPROVAL_APPROVED = "APPROVED";
    private static final String APPROVAL_REJECTED = "REJECTED";
    private static final String APPROVAL_USED = "USED";
    private static final String APPROVAL_CANCELLED = "CANCELLED";
    private static final String SCHEDULE_SCHEDULED = "SCHEDULED";
    private static final String SCHEDULE_EXECUTED = "EXECUTED";
    private static final String SCHEDULE_FAILED = "FAILED";

    @Resource
    private IKeyRepository keyRepository;
    @Resource
    private ILocaleRegistryRepository localeRegistryRepository;
    @Resource
    private INamespaceRepository namespaceRepository;
    @Resource
    private IRuleSetRepository ruleSetRepository;
    @Resource
    private IMappingSetRepository mappingSetRepository;
    @Resource
    private IReleaseRepository releaseRepository;
    @Resource
    private IActivePointerRepository activePointerRepository;
    @Resource
    private IAuditRepository auditRepository;
    @Resource
    private IReleaseApprovalRepository approvalRepository;
    @Resource
    private ISnapshotArtifactPort snapshotArtifactPort;
    @Resource
    private ISnapshotCodecPort snapshotCodecPort;
    @Resource
    private IReleaseValidateService releaseValidateService;
    @Resource
    private ISnapshotBuildService snapshotBuildService;
    @Resource
    private IReleaseScopeRepository scopeRepository;
    @Resource
    private IGlossaryRepository glossaryRepository;
    @Resource
    private ObjectMapper objectMapper;

    @Value("${wrench.i18n.control.release.scope:default}")
    private String defaultScope;
    @Value("${wrench.i18n.control.release.default-locale:zh-CN}")
    private String defaultLocale;
    @Value("${wrench.i18n.control.release.max-shard-keys:5000}")
    private int maxShardKeys;
    @Value("${wrench.i18n.control.release.max-shard-bytes:524288}")
    private long maxShardBytes;
    @Value("${wrench.i18n.control.release.materialize-fallback:true}")
    private boolean materializeFallback;
    @Value("${wrench.i18n.control.release.require-reviewed:false}")
    private boolean requireReviewed;
    @Value("${wrench.i18n.control.release.require-approval:false}")
    private boolean requireApproval;

    @Override
    public ValidationReportDTO validate(String scope) {
        String target = targetScope(scope);
        ReleaseValidateBackEntity back = releaseValidateService.validate(collect(target));
        return ValidationReportDTO.builder()
                .passed(!back.hasErrors())
                .errors(new ArrayList<>(back.getErrors()))
                .warnings(new ArrayList<>(back.getWarnings()))
                .build();
    }

    @Override
    public ReleaseResponseDTO publish(String scope, String operator, String note) {
        return publish(scope, operator, note, null);
    }

    @Override
    public ReleaseResponseDTO publish(String scope, String operator, String note, Long approvalId) {
        String target = targetScope(scope);
        String op = operatorOf(operator);
        ReleaseApprovalEntity approval = resolveApproval(target, approvalId);
        ReleaseValidateCommandEntity command = collect(target);
        if (approval != null) {
            DraftContent draft = draftContent(command);
            if (!Objects.equals(approval.getDraftFingerprint(), draft.fingerprint)) {
                throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED,
                        "草稿内容在提交审批后已发生变化，请重新提交审批");
            }
        }
        ReleaseValidateBackEntity report = releaseValidateService.validate(command);
        if (report.hasErrors()) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED, String.join("; ", report.getErrors()));
        }
        long version = releaseRepository.createBuilding(target, op, note);
        try {
            SnapshotBuildResultVO result = snapshotBuildService.build(command, version);
            releaseRepository.markReady(version, result.getManifestChecksum(), result.getShardCount(),
                    result.getKeyCount(), result.getSummaryJson());
            releaseRepository.saveShards(version, result.getShards());
            long expectedActive = activePointerRepository.find(target)
                    .map(ActivePointerAggregate::getActiveVersion).orElse(0L);
            if (!activePointerRepository.compareAndSet(target, expectedActive, version, op)) {
                throw new AppException(ResponseCode.POINTER_CAS_CONFLICT,
                        "active pointer changed concurrently, built version " + version + " was not activated");
            }
        } catch (RuntimeException e) {
            try {
                releaseRepository.markFailed(version, e.getMessage());
            } catch (RuntimeException ignored) {
                // 保留 BUILDING 状态即可，下次发布继续递增版本
            }
            throw e;
        }
        if (approval != null) {
            ReleaseApprovalEntity latest = approvalRepository.findById(approval.getId()).orElse(approval);
            latest.setStatus(APPROVAL_USED);
            if (latest.getScheduleStatus() != null) {
                latest.setScheduleStatus(SCHEDULE_EXECUTED);
            }
            latest.setScheduleError(null);
            approvalRepository.update(latest);
        }
        String approvalPart = approval == null ? "" : ",\"approvalId\":" + approval.getId();
        audit("RELEASE", String.valueOf(version), "PUBLISH", null,
                "{\"version\":" + version + ",\"scope\":\"" + jsonEscape(target) + "\"" + approvalPart + "}", op);
        return detail(target, version);
    }

    private ReleaseApprovalEntity resolveApproval(String targetScope, Long approvalId) {
        if (approvalId == null) {
            if (requireApproval) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER,
                        "已开启发布审批开关，请先提交发布审批并在发布时传入 approvalId");
            }
            return null;
        }
        ReleaseApprovalEntity approval = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND, "approval not found: " + approvalId));
        if (!targetScope.equals(approval.getScope())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "approval scope mismatch");
        }
        if (!APPROVAL_APPROVED.equals(approval.getStatus())) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED,
                    "审批单状态不可用于发布: " + approval.getStatus());
        }
        return approval;
    }

    @Override
    public ReleaseResponseDTO rollback(String scope, Long targetVersion, String reason, String operator) {
        String target = targetScope(scope);
        String op = operatorOf(operator);
        if (targetVersion == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "targetVersion is required");
        }
        ReleaseAggregate release = releaseRepository.findByVersion(targetVersion)
                .orElseThrow(() -> new AppException(ResponseCode.RELEASE_NOT_FOUND, "release not found: " + targetVersion));
        if (release.getScope() != null && !release.getScope().isBlank() && !target.equals(release.getScope())) {
            throw new AppException(ResponseCode.RELEASE_NOT_FOUND,
                    "release " + targetVersion + " belongs to scope " + release.getScope());
        }
        if (!release.isReady()) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED, "release is not READY: " + targetVersion);
        }
        if (!snapshotArtifactPort.manifestExists(targetVersion)) {
            throw new AppException(ResponseCode.RELEASE_NOT_FOUND, "manifest missing for release: " + targetVersion);
        }
        long expectedActive = activePointerRepository.find(target)
                .map(ActivePointerAggregate::getActiveVersion).orElse(0L);
        if (!activePointerRepository.compareAndSet(target, expectedActive, targetVersion, op)) {
            throw new AppException(ResponseCode.POINTER_CAS_CONFLICT, "active pointer changed concurrently");
        }
        String safeReason = jsonEscape(reason);
        audit("POINTER", target, "ROLLBACK",
                "{\"activeVersion\":" + expectedActive + "}",
                "{\"activeVersion\":" + targetVersion + ",\"reason\":\"" + safeReason + "\"}", op);
        return detail(target, targetVersion);
    }

    @Override
    public List<ReleaseResponseDTO> list(String scope) {
        return releaseRepository.list(targetScope(scope)).stream().map(this::toReleaseResponse).toList();
    }

    @Override
    public ReleaseResponseDTO detail(String scope, Long version) {
        String target = targetScope(scope);
        if (version == null) {
            throw new AppException(ResponseCode.RELEASE_NOT_FOUND, "version is required");
        }
        ReleaseAggregate aggregate = releaseRepository.findByVersion(version)
                .orElseThrow(() -> new AppException(ResponseCode.RELEASE_NOT_FOUND, "release not found: " + version));
        if (aggregate.getScope() != null && !aggregate.getScope().isBlank()
                && !target.equals(aggregate.getScope())) {
            throw new AppException(ResponseCode.RELEASE_NOT_FOUND,
                    "release " + version + " belongs to scope " + aggregate.getScope());
        }
        return toReleaseResponse(aggregate);
    }

    @Override
    public PointerResponseDTO pointer(String scope) {
        String target = targetScope(scope);
        ActivePointerAggregate pointer = activePointerRepository.find(target)
                .orElseGet(() -> ActivePointerAggregate.builder()
                        .scope(target).activeVersion(0L).emergencyDisabled(false).rowVersion(0).build());
        return toPointerResponse(pointer);
    }

    @Override
    public void emergency(String scope, boolean disabled, String reason, LocalDateTime until, String operator) {
        String target = targetScope(scope);
        String op = operatorOf(operator);
        if (disabled && (reason == null || reason.isBlank())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "reason is required when enabling emergency");
        }
        if (disabled && until != null && !until.isAfter(LocalDateTime.now())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "emergency until must be in the future");
        }
        String trimmedReason = disabled ? reason.trim() : null;
        LocalDateTime effectiveUntil = disabled ? until : null;
        if (!activePointerRepository.setEmergency(target, disabled, trimmedReason, effectiveUntil, op)) {
            throw new AppException(ResponseCode.NOT_FOUND, "active pointer not found: " + target);
        }
        String untilJson = effectiveUntil == null ? "null" : "\"" + effectiveUntil + "\"";
        audit("POINTER", target, disabled ? "EMERGENCY_DISABLE" : "EMERGENCY_ENABLE",
                null, "{\"emergencyDisabled\":" + disabled + ",\"reason\":\"" + jsonEscape(trimmedReason)
                        + "\",\"emergencyUntil\":" + untilJson + "}", op);
    }

    @Override
    public boolean autoRecoverEmergency() {
        boolean recovered = false;
        for (ReleaseScopeEntity scopeEntity : scopeRepository.listAll()) {
            ActivePointerAggregate pointer = activePointerRepository.find(scopeEntity.getScope()).orElse(null);
            if (pointer == null || !Boolean.TRUE.equals(pointer.getEmergencyDisabled())
                    || pointer.getEmergencyUntil() == null
                    || LocalDateTime.now().isBefore(pointer.getEmergencyUntil())) {
                continue;
            }
            if (activePointerRepository.setEmergency(pointer.getScope(), false, null, null, "scheduler")) {
                audit("POINTER", pointer.getScope(), "EMERGENCY_AUTO_ENABLE", null,
                        "{\"emergencyDisabled\":false,\"reason\":\"until " + pointer.getEmergencyUntil()
                                + " reached\"}", "scheduler");
                recovered = true;
            }
        }
        return recovered;
    }

    @Override
    public ReleaseDiffDTO diff(String scope, Long fromVersion, Long toVersion) {
        String target = targetScope(scope);
        if (fromVersion == null || toVersion == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "from and to versions are required");
        }
        if (fromVersion.equals(toVersion)) {
            return ReleaseDiffDTO.builder().fromVersion(fromVersion).toVersion(toVersion).build();
        }
        SnapshotContent before = loadContent(target, fromVersion);
        SnapshotContent after = loadContent(target, toVersion);
        return diffContents(fromVersion, toVersion, before, after);
    }

    @Override
    public ReleaseDiffDTO draftDiff(String scope, Long baseVersion) {
        String target = targetScope(scope);
        long base = baseVersion != null ? baseVersion : pointer(target).getActiveVersion();
        SnapshotContent before = loadContent(target, base);
        DraftContent draft = draftContent(collect(target));
        ReleaseDiffDTO dto = diffContents(base, 0L, before, draft.content);
        dto.setDraft(true);
        return dto;
    }

    private ReleaseDiffDTO diffContents(long fromVersion, long toVersion, SnapshotContent before, SnapshotContent after) {
        Set<String> allKeys = new TreeSet<>();
        allKeys.addAll(before.translations.keySet());
        allKeys.addAll(after.translations.keySet());
        List<String> addedKeys = new ArrayList<>();
        List<String> removedKeys = new ArrayList<>();
        List<TranslationChangeDTO> changes = new ArrayList<>();
        for (String key : allKeys) {
            Map<String, String> oldLocales = before.translations.get(key);
            Map<String, String> newLocales = after.translations.get(key);
            if (oldLocales == null) {
                addedKeys.add(key);
            } else if (newLocales == null) {
                removedKeys.add(key);
            }
            Map<String, String> oldMap = oldLocales == null ? Map.of() : oldLocales;
            Map<String, String> newMap = newLocales == null ? Map.of() : newLocales;
            Set<String> locales = new TreeSet<>();
            locales.addAll(oldMap.keySet());
            locales.addAll(newMap.keySet());
            for (String locale : locales) {
                String oldValue = oldMap.get(locale);
                String newValue = newMap.get(locale);
                if (!Objects.equals(oldValue, newValue)) {
                    changes.add(TranslationChangeDTO.builder()
                            .fullKey(key).locale(locale).before(oldValue).after(newValue).build());
                }
            }
        }
        List<String> addedMappings = new ArrayList<>();
        List<String> removedMappings = new ArrayList<>();
        List<String> changedMappings = new ArrayList<>();
        Set<String> mappingIds = new LinkedHashSet<>();
        mappingIds.addAll(before.mappingShas.keySet());
        mappingIds.addAll(after.mappingShas.keySet());
        for (String id : mappingIds) {
            String oldSha = before.mappingShas.get(id);
            String newSha = after.mappingShas.get(id);
            if (oldSha == null) {
                addedMappings.add(id);
            } else if (newSha == null) {
                removedMappings.add(id);
            } else if (!Objects.equals(oldSha, newSha)) {
                changedMappings.add(id);
            }
        }
        return ReleaseDiffDTO.builder()
                .fromVersion(fromVersion)
                .toVersion(toVersion)
                .addedKeys(addedKeys)
                .removedKeys(removedKeys)
                .translationChanges(changes)
                .rulesChanged(!Objects.equals(before.rulesSha, after.rulesSha))
                .addedMappingSets(addedMappings)
                .removedMappingSets(removedMappings)
                .changedMappingSets(changedMappings)
                .build();
    }

    // ==================== 发布审批与定时发布 ====================

    @Override
    public List<ReleaseApprovalResponseDTO> listApprovals(String scope, int limit) {
        String target = targetScope(scope);
        int safeLimit = Math.max(1, Math.min(limit, 200));
        return approvalRepository.listByScope(target, safeLimit).stream().map(this::toApprovalResponse).toList();
    }

    @Override
    public ReleaseApprovalResponseDTO submitApproval(String scope, String operator, String note,
                                                     LocalDateTime publishAt) {
        String target = targetScope(scope);
        String op = operatorOf(operator);
        ReleaseValidateCommandEntity command = collect(target);
        ReleaseValidateBackEntity report = releaseValidateService.validate(command);
        if (report.hasErrors()) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED, String.join("; ", report.getErrors()));
        }
        if (publishAt != null && !publishAt.isAfter(LocalDateTime.now())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "publishAt must be in the future");
        }
        String fingerprint = draftContent(command).fingerprint;
        ReleaseApprovalEntity entity = ReleaseApprovalEntity.builder()
                .scope(target)
                .status(APPROVAL_PENDING)
                .draftFingerprint(fingerprint)
                .note(note)
                .requestedBy(op)
                .requestedAt(LocalDateTime.now())
                .publishAt(publishAt)
                .build();
        long id = approvalRepository.insert(entity);
        entity.setId(id);
        audit("RELEASE_APPROVAL", String.valueOf(id), "APPROVAL_REQUEST", null,
                "{\"status\":\"PENDING\",\"publishAt\":" + (publishAt == null ? "null" : "\"" + publishAt + "\"")
                        + ",\"note\":\"" + jsonEscape(note) + "\"}", op);
        return toApprovalResponse(entity);
    }

    @Override
    public ReleaseApprovalResponseDTO approveApproval(Long id, String note, String operator) {
        String op = operatorOf(operator);
        ReleaseApprovalEntity entity = requireApprovalEntity(id);
        if (!APPROVAL_PENDING.equals(entity.getStatus())) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED,
                    "only PENDING approval can be approved, current=" + entity.getStatus());
        }
        if (op.equalsIgnoreCase(entity.getRequestedBy())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "审批人不能与申请人相同");
        }
        entity.setStatus(APPROVAL_APPROVED);
        entity.setApprovedBy(op);
        entity.setApprovedAt(LocalDateTime.now());
        entity.setApprovalNote(note);
        if (entity.getPublishAt() != null) {
            entity.setScheduleStatus(SCHEDULE_SCHEDULED);
        }
        approvalRepository.update(entity);
        audit("RELEASE_APPROVAL", String.valueOf(entity.getId()), "APPROVAL_APPROVE", null,
                "{\"status\":\"APPROVED\",\"publishAt\":" + (entity.getPublishAt() == null
                        ? "null" : "\"" + entity.getPublishAt() + "\"") + ",\"note\":\"" + jsonEscape(note) + "\"}", op);
        return toApprovalResponse(entity);
    }

    @Override
    public ReleaseApprovalResponseDTO rejectApproval(Long id, String note, String operator) {
        String op = operatorOf(operator);
        ReleaseApprovalEntity entity = requireApprovalEntity(id);
        if (!APPROVAL_PENDING.equals(entity.getStatus())) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED,
                    "only PENDING approval can be rejected, current=" + entity.getStatus());
        }
        if (op.equalsIgnoreCase(entity.getRequestedBy())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "审批人不能与申请人相同");
        }
        entity.setStatus(APPROVAL_REJECTED);
        entity.setApprovedBy(op);
        entity.setApprovedAt(LocalDateTime.now());
        entity.setApprovalNote(note);
        approvalRepository.update(entity);
        audit("RELEASE_APPROVAL", String.valueOf(entity.getId()), "APPROVAL_REJECT", null,
                "{\"status\":\"REJECTED\",\"note\":\"" + jsonEscape(note) + "\"}", op);
        return toApprovalResponse(entity);
    }

    @Override
    public ReleaseApprovalResponseDTO cancelApproval(Long id, String operator) {
        String op = operatorOf(operator);
        ReleaseApprovalEntity entity = requireApprovalEntity(id);
        if (!APPROVAL_PENDING.equals(entity.getStatus()) && !APPROVAL_APPROVED.equals(entity.getStatus())) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED,
                    "only PENDING/APPROVED approval can be cancelled, current=" + entity.getStatus());
        }
        entity.setStatus(APPROVAL_CANCELLED);
        entity.setScheduleStatus(null);
        entity.setScheduleError(null);
        approvalRepository.update(entity);
        audit("RELEASE_APPROVAL", String.valueOf(entity.getId()), "APPROVAL_CANCEL", null,
                "{\"status\":\"CANCELLED\"}", op);
        return toApprovalResponse(entity);
    }

    @Override
    public int executeDueSchedules() {
        List<ReleaseApprovalEntity> due = approvalRepository.listDueScheduled(LocalDateTime.now(), 20);
        int executed = 0;
        for (ReleaseApprovalEntity entity : due) {
            try {
                String note = "定时发布" + (entity.getNote() == null || entity.getNote().isBlank()
                        ? "" : "：" + entity.getNote());
                publish(entity.getScope(), "scheduler", note, entity.getId());
                executed++;
            } catch (RuntimeException e) {
                entity.setScheduleStatus(SCHEDULE_FAILED);
                String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                entity.setScheduleError(message.length() > 500 ? message.substring(0, 500) : message);
                approvalRepository.update(entity);
                audit("RELEASE_APPROVAL", String.valueOf(entity.getId()), "SCHEDULE_FAILED", null,
                        "{\"error\":\"" + jsonEscape(entity.getScheduleError()) + "\"}", "scheduler");
            }
        }
        return executed;
    }

    private ReleaseApprovalEntity requireApprovalEntity(Long id) {
        if (id == null) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "approval id is required");
        }
        return approvalRepository.findById(id)
                .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND, "approval not found: " + id));
    }

    private ReleaseApprovalResponseDTO toApprovalResponse(ReleaseApprovalEntity e) {
        return ReleaseApprovalResponseDTO.builder()
                .id(e.getId())
                .scope(e.getScope())
                .status(e.getStatus())
                .draftFingerprint(e.getDraftFingerprint())
                .note(e.getNote())
                .requestedBy(e.getRequestedBy())
                .requestedAt(e.getRequestedAt())
                .approvedBy(e.getApprovedBy())
                .approvedAt(e.getApprovedAt())
                .approvalNote(e.getApprovalNote())
                .publishAt(e.getPublishAt())
                .scheduleStatus(e.getScheduleStatus())
                .scheduleError(e.getScheduleError())
                .build();
    }

    // ==================== 草稿内容／版本内容 ====================

    /**
     * 根据当前数据库草稿构造与快照构建一致的逻辑内容（不落盘），用于审批指纹与草稿差异。
     */
    private DraftContent draftContent(ReleaseValidateCommandEntity command) {
        SnapshotContent content = new SnapshotContent();
        String defaultTag = command.getDefaultLocale();
        boolean materialize = !Boolean.FALSE.equals(command.getMaterializeFallback());
        LocaleRegistryAggregate registry = command.getLocaleRegistry();
        List<String> localeTags = registry == null ? List.of() : registry.enabledTags();
        Map<String, List<String>> chains = new LinkedHashMap<>();
        for (String locale : localeTags) {
            chains.put(locale, buildChain(registry, locale, defaultTag, localeTags));
        }
        Set<String> enabledNamespaces = new HashSet<>();
        if (command.getNamespaces() != null) {
            for (NamespaceAggregate ns : command.getNamespaces()) {
                if (ns != null && ns.getNamespace() != null && !Boolean.FALSE.equals(ns.getEnabled())) {
                    enabledNamespaces.add(ns.getNamespace());
                }
            }
        }
        if (command.getKeys() != null) {
            for (KeyAggregate key : command.getKeys()) {
                if (key == null || !enabledNamespaces.contains(key.getNamespace())) {
                    continue;
                }
                for (String locale : localeTags) {
                    List<String> lookup = materialize ? chains.get(locale) : List.of(locale);
                    TranslationEntity translation = pick(key, lookup);
                    if (translation == null) {
                        continue;
                    }
                    String template = translation.getFormat() == TranslationFormatEnumVO.PLAIN
                            ? escapePlain(translation.getValue()) : translation.getValue();
                    content.translations
                            .computeIfAbsent(key.getFullKey(), k -> new TreeMap<>())
                            .put(locale, template);
                }
            }
        }
        RuleSetAggregate ruleSet = command.getRuleSet() == null
                ? RuleSetAggregate.builder().scope("default").build() : command.getRuleSet();
        content.rulesSha = sha256Hex(gzip(snapshotCodecPort.serializeRules(ruleSet)));
        if (command.getMappingSets() != null) {
            for (MappingSetAggregate set : command.getMappingSets()) {
                if (set == null || Boolean.FALSE.equals(set.getEnabled())) {
                    continue;
                }
                content.mappingShas.put(set.getId(),
                        sha256Hex(gzip(snapshotCodecPort.serializeMappingSet(set))));
            }
        }
        StringBuilder canonical = new StringBuilder();
        content.translations.forEach((key, locales) -> locales.forEach((locale, value) ->
                canonical.append("T|").append(key).append('|').append(locale).append('|')
                        .append(value.length()).append('|').append(value).append('\n')));
        canonical.append("R|").append(content.rulesSha).append('\n');
        content.mappingShas.forEach((id, sha) -> canonical.append("M|").append(id).append('|').append(sha).append('\n'));
        DraftContent draft = new DraftContent();
        draft.content = content;
        draft.fingerprint = sha256Hex(canonical.toString().getBytes(StandardCharsets.UTF_8));
        return draft;
    }

    private List<String> buildChain(LocaleRegistryAggregate registry, String locale, String defaultTag,
                                    List<String> enabledTags) {
        Set<String> chain = new LinkedHashSet<>();
        chain.add(locale);
        Set<String> guard = new HashSet<>();
        LocaleEntity current = registry.find(locale).orElse(null);
        while (current != null && current.getFallback() != null && !current.getFallback().isBlank()
                && guard.add(current.getLocaleTag())) {
            chain.add(current.getFallback());
            current = registry.find(current.getFallback()).orElse(null);
        }
        for (LocaleTagVO tag : LocaleTagVO.parse(locale).fallbackChain()) {
            if (enabledTags.contains(tag.getTag())) {
                chain.add(tag.getTag());
            }
        }
        if (defaultTag != null && enabledTags.contains(defaultTag)) {
            chain.add(defaultTag);
        }
        return List.copyOf(chain);
    }

    private TranslationEntity pick(KeyAggregate key, List<String> lookup) {
        if (key.getTranslations() == null) {
            return null;
        }
        for (String locale : lookup) {
            for (TranslationEntity t : key.getTranslations()) {
                if (locale.equals(t.getLocale())
                        && (t.getChannel() == null || t.getChannel().isBlank())
                        && (t.getTenant() == null || t.getTenant().isBlank())) {
                    return t;
                }
            }
        }
        return null;
    }

    private static String escapePlain(String value) {
        return value == null ? null : value.replace("\\", "\\\\").replace("{", "\\{").replace("}", "\\}");
    }

    private SnapshotContent loadContent(String targetScope, long version) {
        SnapshotContent content = new SnapshotContent();
        if (version <= 0) {
            return content;
        }
        ReleaseAggregate release = releaseRepository.findByVersion(version)
                .orElseThrow(() -> new AppException(ResponseCode.RELEASE_NOT_FOUND, "release not found: " + version));
        if (release.getScope() != null && !release.getScope().isBlank()
                && !targetScope.equals(release.getScope())) {
            throw new AppException(ResponseCode.RELEASE_NOT_FOUND,
                    "release " + version + " belongs to scope " + release.getScope());
        }
        if (!release.isReady()) {
            throw new AppException(ResponseCode.RELEASE_VALIDATION_FAILED, "release is not READY: " + version);
        }
        byte[] manifestBytes = snapshotArtifactPort.getManifest(version);
        if (manifestBytes == null || manifestBytes.length == 0) {
            throw new AppException(ResponseCode.RELEASE_NOT_FOUND, "manifest not found: " + version);
        }
        SnapshotManifestVO manifest;
        try {
            manifest = objectMapper.readValue(manifestBytes, SnapshotManifestVO.class);
        } catch (Exception e) {
            throw new AppException(ResponseCode.RELEASE_BUILD_FAILED, "manifest decode failed: " + e.getMessage());
        }
        content.rulesSha = manifest.getRules() == null ? null : manifest.getRules().getSha256();
        if (manifest.getMappings() != null) {
            for (Map.Entry<String, ArtifactRefVO> entry : manifest.getMappings().entrySet()) {
                content.mappingShas.put(entry.getKey(), entry.getValue() == null ? null : entry.getValue().getSha256());
            }
        }
        if (manifest.getShards() != null) {
            for (ShardRefVO ref : manifest.getShards()) {
                Map<String, String> entries = readShardEntries(ref.getSha256());
                if (entries.isEmpty()) {
                    continue;
                }
                for (Map.Entry<String, String> entry : entries.entrySet()) {
                    content.translations
                            .computeIfAbsent(entry.getKey(), k -> new TreeMap<>())
                            .put(ref.getLocale(), entry.getValue());
                }
            }
        }
        return content;
    }

    private Map<String, String> readShardEntries(String sha) {
        if (sha == null || sha.isBlank()) {
            return Map.of();
        }
        byte[] blob = snapshotArtifactPort.getBlob(sha);
        if (blob == null || blob.length == 0) {
            return Map.of();
        }
        try {
            byte[] json = gunzip(blob);
            Map<String, String> entries = new LinkedHashMap<>();
            var node = objectMapper.readTree(json).path("entries");
            if (node.isObject()) {
                node.fields().forEachRemaining(entry -> entries.put(entry.getKey(), entry.getValue().asText()));
            }
            return entries;
        } catch (Exception e) {
            throw new AppException(ResponseCode.RELEASE_BUILD_FAILED, "shard decode failed: " + sha + " " + e.getMessage());
        }
    }

    private static byte[] gunzip(byte[] gz) throws Exception {
        try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(gz));
             ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(64, gz.length * 2))) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) >= 0) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        } catch (Exception e) {
            String text = new String(gz, StandardCharsets.UTF_8);
            if (text.trim().startsWith("{")) {
                return gz;
            }
            throw e;
        }
    }

    private static byte[] gzip(byte[] plain) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(32, plain.length / 2));
            try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
                gz.write(plain);
            }
            return out.toByteArray();
        } catch (Exception e) {
            throw new AppException(ResponseCode.RELEASE_BUILD_FAILED, "gzip failed: " + e.getMessage());
        }
    }

    private static String sha256Hex(byte[] bytes) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final class SnapshotContent {
        private final Map<String, Map<String, String>> translations = new TreeMap<>();
        private final Map<String, String> mappingShas = new TreeMap<>();
        private String rulesSha;
    }

    private static final class DraftContent {
        private SnapshotContent content;
        private String fingerprint;
    }

    @Override
    public List<AuditResponseDTO> audits(int limit) {
        return auditRepository.listRecent(limit).stream().map(a -> AuditResponseDTO.builder()
                .id(a.getId())
                .targetType(a.getTargetType())
                .targetId(a.getTargetId())
                .action(a.getAction())
                .beforeJson(a.getBeforeJson())
                .afterJson(a.getAfterJson())
                .operator(a.getOperator())
                .traceId(a.getTraceId())
                .createTime(a.getCreateTime())
                .build()).toList();
    }

    private ReleaseValidateCommandEntity collect(String targetScope) {
        return ReleaseValidateCommandEntity.builder()
                .scope(targetScope)
                .defaultLocale(LocaleTagVO.parse(defaultLocale).getTag())
                .materializeFallback(materializeFallback)
                .requireReviewed(requireReviewed)
                .maxShardKeys(maxShardKeys)
                .maxShardBytes(maxShardBytes)
                // 废弃词条不参与发布校验与快照
                .keys(keyRepository.listForSnapshot().stream()
                        .filter(key -> !key.isDeprecated())
                        .toList())
                .localeRegistry(localeRegistryRepository.load())
                .namespaces(namespaceRepository.listAll())
                .ruleSet(ruleSetRepository.loadByScope(targetScope))
                .mappingSets(mappingSetRepository.listAll())
                .glossary(glossaryRepository.list(null, null))
                .build();
    }

    private String targetScope(String requested) {
        String value = requested == null || requested.isBlank() ? defaultScope : requested.trim();
        String normalized = value == null || value.isBlank() ? "default" : value;
        ReleaseScopeEntity scopeEntity = scopeRepository.find(normalized)
                .orElseThrow(() -> new AppException(ResponseCode.NOT_FOUND, "scope not found: " + normalized));
        if (!Boolean.TRUE.equals(scopeEntity.getEnabled())) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER, "scope disabled: " + normalized);
        }
        return normalized;
    }

    private void audit(String targetType, String targetId, String action, String before, String after, String operator) {
        auditRepository.save(AuditRecordEntity.builder()
                .targetType(targetType)
                .targetId(targetId)
                .action(action)
                .beforeJson(before)
                .afterJson(after)
                .operator(operator)
                .createTime(LocalDateTime.now())
                .build());
    }

    private ReleaseResponseDTO toReleaseResponse(ReleaseAggregate a) {
        return ReleaseResponseDTO.builder()
                .version(a.getVersion())
                .status(a.getStatus() == null ? null : a.getStatus().name())
                .manifestChecksum(a.getManifestChecksum())
                .shardCount(a.getShardCount())
                .keyCount(a.getKeyCount())
                .summaryJson(a.getSummaryJson())
                .createdBy(a.getCreatedBy())
                .createTime(a.getCreateTime())
                .note(a.getNote())
                .build();
    }

    private PointerResponseDTO toPointerResponse(ActivePointerAggregate p) {
        return PointerResponseDTO.builder()
                .scope(p.getScope())
                .activeVersion(p.getActiveVersion())
                .previousVersion(p.getPreviousVersion())
                .emergencyDisabled(p.getEmergencyDisabled())
                .emergencyReason(p.getEmergencyReason())
                .emergencyUntil(p.getEmergencyUntil())
                .requireApproval(requireApproval)
                .rowVersion(p.getRowVersion())
                .updatedBy(p.getUpdatedBy())
                .updateTime(p.getUpdateTime())
                .build();
    }

    private String operatorOf(String operator) {
        return operator == null || operator.isBlank() ? DEFAULT_OPERATOR : operator.trim();
    }

    private static String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
