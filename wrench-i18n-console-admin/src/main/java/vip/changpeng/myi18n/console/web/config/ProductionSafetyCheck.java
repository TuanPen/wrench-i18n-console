package vip.changpeng.myi18n.console.web.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 生产环境启动安全检查：弱密钥、空分发令牌、默认管理员密码。
 */
@Component
public class ProductionSafetyCheck implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductionSafetyCheck.class);
    private static final String DEFAULT_TOKEN_SECRET = "abcdefghijklmnopqrstuvwxyz";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private final Environment environment;
    private final DataSource dataSource;
    private final String tokenSecret;
    private final String internalToken;
    private final String distributionType;
    private final String distributionLocalDir;
    private final boolean distributionStrict;

    public ProductionSafetyCheck(Environment environment, DataSource dataSource,
                                 @Value("${token.secret:}") String tokenSecret,
                                 @Value("${wrench.i18n.control.internal-token:}") String internalToken,
                                 @Value("${wrench.i18n.control.distribution.type:local}") String distributionType,
                                 @Value("${wrench.i18n.control.distribution.local-dir:./data/distribution}")
                                 String distributionLocalDir,
                                 @Value("${wrench.i18n.control.distribution.strict:false}") boolean distributionStrict) {
        this.environment = environment;
        this.dataSource = dataSource;
        this.tokenSecret = tokenSecret;
        this.internalToken = internalToken;
        this.distributionType = distributionType;
        this.distributionLocalDir = distributionLocalDir;
        this.distributionStrict = distributionStrict;
    }

    @Override
    public void run(ApplicationArguments args) {
        checkDistributionStorage();
        boolean production = environment.acceptsProfiles(Profiles.of("prod", "production"));
        boolean weakSecret = tokenSecret == null || tokenSecret.isBlank()
                || DEFAULT_TOKEN_SECRET.equals(tokenSecret.trim());
        boolean missingInternalToken = internalToken == null || internalToken.isBlank();
        boolean defaultAdminPassword = hasDefaultAdminPassword();

        if (production) {
            if (weakSecret) {
                throw new IllegalStateException("生产环境必须设置非默认的 TOKEN_SECRET");
            }
            if (missingInternalToken) {
                throw new IllegalStateException("生产环境必须设置 I18N_INTERNAL_TOKEN");
            }
            if (defaultAdminPassword) {
                throw new IllegalStateException("生产环境禁止 admin 使用默认密码 admin123，请先修改密码");
            }
            return;
        }
        if (weakSecret) {
            log.warn("当前使用默认 TOKEN_SECRET，仅可用于本地开发");
        }
        if (missingInternalToken) {
            log.warn("未设置 I18N_INTERNAL_TOKEN，分发接口令牌校验将关闭");
        }
        if (defaultAdminPassword) {
            log.warn("admin 仍使用默认密码，生产环境启动将被拦截");
        }
    }

    private void checkDistributionStorage() {
        boolean local = distributionType == null || distributionType.isBlank()
                || "local".equalsIgnoreCase(distributionType.trim());
        if (!local) {
            return;
        }
        String message = "分发存储为 local（" + distributionLocalDir
                + "）：仅适用于单实例控制台或所有实例共享同一目录；多实例部署请改用 s3（MinIO/S3）";
        if (distributionStrict) {
            throw new IllegalStateException(message + "；已开启 I18N_DISTRIBUTION_STRICT 拦截");
        }
        log.warn("{}", message);
    }

    private boolean hasDefaultAdminPassword() {
        String sql = "select password from sys_user where user_name = ? and del_flag = '0' limit 1";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "admin");
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String hash = rs.getString(1);
                return hash != null && hash.startsWith("$2")
                        && new BCryptPasswordEncoder().matches(DEFAULT_ADMIN_PASSWORD, hash);
            }
        } catch (Exception e) {
            log.warn("检查默认管理员密码失败：{}", e.getMessage());
            return false;
        }
    }
}
