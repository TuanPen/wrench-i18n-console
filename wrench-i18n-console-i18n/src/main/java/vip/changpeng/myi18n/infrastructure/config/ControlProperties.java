package vip.changpeng.myi18n.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 控制面配置。前缀 wrench.i18n.control。
 */
@Data
@Component
@ConfigurationProperties(prefix = "wrench.i18n.control")
public class ControlProperties {

    private String internalToken = "";
    private String adminToken = "";
    private Distribution distribution = new Distribution();
    private Release release = new Release();

    @Data
    public static class Distribution {
        /** local 或 s3（MinIO / S3 兼容） */
        private String type = "local";
        private String localDir = "./data/distribution";
        private S3 s3 = new S3();
    }

    @Data
    public static class S3 {
        private String endpoint = "http://127.0.0.1:9000";
        private String accessKey = "minioadmin";
        private String secretKey = "minioadmin";
        private String bucket = "wrench-i18n";
        private String region = "us-east-1";
    }

    @Data
    public static class Release {
        private String scope = "default";
        private String defaultLocale = "zh-CN";
        private Integer maxShardKeys = 5000;
        private Long maxShardBytes = 524288L;
        private Boolean materializeFallback = true;
        private Boolean requireReviewed = false;
        private Integer retentionVersions = 5;
        private Integer retentionDays = 7;
    }
}
