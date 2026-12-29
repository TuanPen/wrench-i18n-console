package vip.changpeng.myi18n.infrastructure.adapter.port.control;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.domain.release.adapter.port.ISnapshotArtifactPort;
import vip.changpeng.myi18n.infrastructure.gateway.control.SnapshotArtifactGatewayService;

@Component
public class SnapshotArtifactPort implements ISnapshotArtifactPort {

    @Resource
    private SnapshotArtifactGatewayService artifactGatewayService;

    @Override
    public boolean blobExists(String sha256) {
        return artifactGatewayService.blobExists(sha256);
    }

    @Override
    public void putBlob(String sha256, byte[] content) {
        artifactGatewayService.putBlob(sha256, content);
    }

    @Override
    public boolean manifestExists(long version) {
        return artifactGatewayService.manifestExists(version);
    }

    @Override
    public void putManifest(long version, byte[] content) {
        artifactGatewayService.putManifest(version, content);
    }

    @Override
    public byte[] getBlob(String sha256) {
        return artifactGatewayService.getBlob(sha256);
    }

    @Override
    public byte[] getManifest(long version) {
        return artifactGatewayService.getManifest(version);
    }
}
