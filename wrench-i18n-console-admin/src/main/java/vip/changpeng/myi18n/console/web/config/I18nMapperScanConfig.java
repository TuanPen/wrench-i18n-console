package vip.changpeng.myi18n.console.web.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * 扫描国际化控制面的 MyBatis DAO。
 */
@Configuration
@MapperScan("vip.changpeng.myi18n.infrastructure.dao")
public class I18nMapperScanConfig {
}
