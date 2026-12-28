package vip.changpeng.myi18n.console.web.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.changpeng.myi18n.cases.collab.ICollabCase;
import vip.changpeng.myi18n.cases.release.IReleaseCase;

/**
 * 控制台维护任务：执行到期定时发布与应急总闸到期自动恢复。
 * 多实例控制台部署时只应在一个实例开启（console.maintenance.enabled=true），避免重复执行。
 */
@Component
public class ConsoleMaintenanceJob {

    private static final Logger log = LoggerFactory.getLogger(ConsoleMaintenanceJob.class);

    private final IReleaseCase releaseCase;
    private final ICollabCase collabCase;

    @Value("${console.maintenance.enabled:true}")
    private boolean enabled;

    public ConsoleMaintenanceJob(IReleaseCase releaseCase, ICollabCase collabCase) {
        this.releaseCase = releaseCase;
        this.collabCase = collabCase;
    }

    @Scheduled(initialDelayString = "${console.maintenance.initial-delay-ms:15000}",
            fixedDelayString = "${console.maintenance.interval-ms:10000}")
    public void run() {
        if (!enabled) {
            return;
        }
        try {
            int executed = releaseCase.executeDueSchedules();
            if (executed > 0) {
                log.info("scheduled releases executed: {}", executed);
            }
        } catch (RuntimeException e) {
            log.warn("scheduled release job failed: {}", e.getMessage());
        }
        try {
            if (releaseCase.autoRecoverEmergency()) {
                log.info("emergency switch auto recovered after until reached");
            }
        } catch (RuntimeException e) {
            log.warn("emergency auto recover job failed: {}", e.getMessage());
        }
        try {
            int reminded = collabCase.sendReviewTaskReminders();
            if (reminded > 0) {
                log.info("review task reminders: {}", reminded);
            }
        } catch (RuntimeException e) {
            log.warn("review task reminder job failed: {}", e.getMessage());
        }
    }
}
