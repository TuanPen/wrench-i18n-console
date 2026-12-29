package vip.changpeng.myi18n.cases.release.impl;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.api.dto.inner.DistributionPointerDTO;
import vip.changpeng.myi18n.cases.release.IDistributionCase;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotArtifactPort;
import vip.changpeng.myi18n.domain.release.adapter.repository.IActivePointerRepository;
import vip.changpeng.myi18n.domain.release.adapter.repository.IReleaseRepository;
import vip.changpeng.myi18n.domain.release.model.aggregate.ActivePointerAggregate;
import vip.changpeng.myi18n.domain.release.model.aggregate.ReleaseAggregate;

@Service
public class DistributionCaseImpl implements IDistributionCase {

    @Resource
    private IReleaseRepository releaseRepository;
    @Resource
    private IActivePointerRepository activePointerRepository;
    @Resource
    private ISnapshotArtifactPort snapshotArtifactPort;

    @Value("${wrench.i18n.control.internal-token:}")
    private String internalToken;

    @Override
    public boolean tokenValid(String token) {
        if (internalToken == null || internalToken.isBlank()) {
            return true;
        }
        return internalToken.equals(token);
    }

    @Override
    public DistributionPointerDTO pointer(String scope) {
        String targetScope = scope == null || scope.isBlank() ? "default" : scope.trim();
        ActivePointerAggregate pointer = activePointerRepository.find(targetScope).orElse(null);
        long active = pointer == null || pointer.getActiveVersion() == null ? 0L : pointer.getActiveVersion();
        String checksum = "";
        String updatedAt = null;
        if (active > 0) {
            ReleaseAggregate release = releaseRepository.findByVersion(active).orElse(null);
            if (release != null && release.getManifestChecksum() != null) {
                checksum = release.getManifestChecksum();
            }
        }
        if (pointer != null && pointer.getUpdateTime() != null) {
            updatedAt = pointer.getUpdateTime().toString();
        }
        return DistributionPointerDTO.builder()
                .scope(targetScope)
                .activeVersion(active)
                .emergencyDisabled(pointer != null && Boolean.TRUE.equals(pointer.getEmergencyDisabled()))
                .manifestChecksum(checksum)
                .updatedAt(updatedAt)
                .build();
    }

    @Override
    public byte[] manifest(long version) {
        return snapshotArtifactPort.getManifest(version);
    }

    @Override
    public byte[] blob(String sha256) {
        return snapshotArtifactPort.getBlob(sha256);
    }
}
