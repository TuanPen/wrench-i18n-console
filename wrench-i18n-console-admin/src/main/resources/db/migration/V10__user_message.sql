-- V10：站内消息（审校任务分配通知与截止前定时提醒）
CREATE TABLE IF NOT EXISTS `i18n_user_message`
(
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_name`   VARCHAR(64)   NOT NULL COMMENT '接收人登录用户名',
    `title`       VARCHAR(255)  NOT NULL COMMENT '消息标题',
    `content`     VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '消息内容',
    `msg_type`    VARCHAR(32)   NOT NULL DEFAULT 'SYSTEM' COMMENT '消息类型：SYSTEM/TASK_ASSIGN/TASK_REMIND',
    `biz_type`    VARCHAR(32)   NOT NULL DEFAULT '' COMMENT '业务类型：REVIEW_TASK',
    `biz_id`      BIGINT        NULL COMMENT '业务ID（审校任务ID）',
    `read_flag`   TINYINT       NOT NULL DEFAULT 0 COMMENT '是否已读：0 未读 / 1 已读',
    `create_time` DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `update_time` DATETIME(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_msg_read` (`user_name`, `read_flag`),
    KEY `idx_user_msg_biz` (`biz_type`, `biz_id`)
) ENGINE = InnoDB COMMENT = '站内消息';
