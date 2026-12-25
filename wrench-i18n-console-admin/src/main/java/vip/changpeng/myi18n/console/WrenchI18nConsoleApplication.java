package vip.changpeng.myi18n.console;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动程序
 * 
 * @author wrench
 */
@EnableScheduling
@SpringBootApplication(
        scanBasePackages = {
                "vip.changpeng.myi18n.console",
                "vip.changpeng.myi18n.trigger.http.admin",
                "vip.changpeng.myi18n.trigger.http.distribution",
                "vip.changpeng.myi18n.trigger.http.common",
                "vip.changpeng.myi18n.cases.catalog",
                "vip.changpeng.myi18n.cases.policy",
                "vip.changpeng.myi18n.cases.release",
                "vip.changpeng.myi18n.cases.collab",
                "vip.changpeng.myi18n.domain.catalog",
                "vip.changpeng.myi18n.domain.policy",
                "vip.changpeng.myi18n.domain.release",
                "vip.changpeng.myi18n.domain.collab",
                "vip.changpeng.myi18n.domain.shared",
                "vip.changpeng.myi18n.infrastructure.adapter.port.control",
                "vip.changpeng.myi18n.infrastructure.adapter.repository.control",
                "vip.changpeng.myi18n.infrastructure.gateway.control",
                "vip.changpeng.myi18n.infrastructure.config"
        },
        exclude = { DataSourceAutoConfiguration.class })
public class WrenchI18nConsoleApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(WrenchI18nConsoleApplication.class, args);
        System.out.println("Wrench i18n control plane started");
    }
}
