package vip.changpeng.myi18n.infrastructure.gateway.control;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.changpeng.myi18n.infrastructure.config.ControlProperties;
import vip.changpeng.myi18n.types.enums.ResponseCode;
import vip.changpeng.myi18n.types.exception.AppException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * 快照产物存储网关：本地目录或 S3 兼容对象存储（MinIO）。
 * 布局：blobs/{sha256}、manifests/{version}.json
 */
@Slf4j
@Service
public class SnapshotArtifactGatewayService {

    @Resource
    private ControlProperties properties;

    private volatile MinioClient minioClient;

    public boolean blobExists(String sha256) {
        return exists("blobs/" + sha256);
    }

    public void putBlob(String sha256, byte[] content) {
        put("blobs/" + sha256, content);
    }

    public boolean manifestExists(long version) {
        return exists("manifests/" + version + ".json");
    }

    public void putManifest(long version, byte[] content) {
        put("manifests/" + version + ".json", content);
    }

    public byte[] getBlob(String sha256) {
        return get("blobs/" + sha256);
    }

    public byte[] getManifest(long version) {
        return get("manifests/" + version + ".json");
    }

    private boolean isS3() {
        return "s3".equalsIgnoreCase(properties.getDistribution().getType());
    }

    private boolean exists(String key) {
        if (!isS3()) {
            return Files.exists(localPath(key));
        }
        try {
            client().statObject(StatObjectArgs.builder().bucket(bucket()).object(key).build());
            return true;
        } catch (ErrorResponseException e) {
            String code = e.errorResponse() == null ? null : e.errorResponse().code();
            if ("NoSuchKey".equals(code) || "NoSuchBucket".equals(code)) {
                return false;
            }
            throw new AppException(ResponseCode.SYSTEM_ERROR, "artifact store error: " + e.getMessage());
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "artifact store error: " + e.getMessage());
        }
    }

    private void put(String key, byte[] content) {
        if (!isS3()) {
            try {
                Path path = localPath(key);
                Files.createDirectories(path.getParent());
                Files.write(path, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE);
                return;
            } catch (Exception e) {
                throw new AppException(ResponseCode.SYSTEM_ERROR, "local artifact store error: " + e.getMessage());
            }
        }
        try {
            ensureBucket();
            client().putObject(PutObjectArgs.builder()
                    .bucket(bucket())
                    .object(key)
                    .stream(new ByteArrayInputStream(content), content.length, -1)
                    .contentType("application/octet-stream")
                    .build());
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "s3 artifact store error: " + e.getMessage());
        }
    }

    private byte[] get(String key) {
        if (!isS3()) {
            Path path = localPath(key);
            if (!Files.exists(path)) {
                return null;
            }
            try {
                return Files.readAllBytes(path);
            } catch (Exception e) {
                throw new AppException(ResponseCode.SYSTEM_ERROR, "local artifact store error: " + e.getMessage());
            }
        }
        try (InputStream in = client().getObject(GetObjectArgs.builder().bucket(bucket()).object(key).build())) {
            return in.readAllBytes();
        } catch (ErrorResponseException e) {
            String code = e.errorResponse() == null ? null : e.errorResponse().code();
            if ("NoSuchKey".equals(code) || "NoSuchBucket".equals(code)) {
                return null;
            }
            throw new AppException(ResponseCode.SYSTEM_ERROR, "s3 artifact store error: " + e.getMessage());
        } catch (Exception e) {
            throw new AppException(ResponseCode.SYSTEM_ERROR, "s3 artifact store error: " + e.getMessage());
        }
    }

    private Path localPath(String key) {
        return Paths.get(properties.getDistribution().getLocalDir()).resolve(key);
    }

    private String bucket() {
        return properties.getDistribution().getS3().getBucket();
    }

    private MinioClient client() {
        MinioClient local = minioClient;
        if (local == null) {
            synchronized (this) {
                local = minioClient;
                if (local == null) {
                    ControlProperties.S3 s3 = properties.getDistribution().getS3();
                    local = MinioClient.builder()
                            .endpoint(s3.getEndpoint())
                            .credentials(s3.getAccessKey(), s3.getSecretKey())
                            .region(s3.getRegion())
                            .build();
                    minioClient = local;
                }
            }
        }
        return local;
    }

    private void ensureBucket() throws Exception {
        MinioClient client = client();
        if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket()).build())) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket()).build());
        }
    }
}
