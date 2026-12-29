package vip.changpeng.myi18n.domain.release.adapter.port;

/**
 * 快照产物存储端口（本地目录或 S3 兼容对象存储）。产物不可变、按内容寻址。
 */
public interface ISnapshotArtifactPort {

    boolean blobExists(String sha256);

    void putBlob(String sha256, byte[] content);

    boolean manifestExists(long version);

    void putManifest(long version, byte[] content);

    /** 不存在返回 null */
    byte[] getBlob(String sha256);

    /** 不存在返回 null */
    byte[] getManifest(long version);
}
