SET NAMES utf8mb4;

-- V3：发布审批/定时发布、应急总闸原因与到期自动恢复、发布审批按钮权限（可重复执行）

ALTER TABLE i18n_active_pointer
    ADD COLUMN emergency_reason VARCHAR(255) NULL COMMENT '应急总闸原因' AFTER emergency_disabled,
    ADD COLUMN emergency_until  DATETIME(3)  NULL COMMENT '应急总闸计划自动恢复时间' AFTER emergency_reason;

CREATE TABLE IF NOT EXISTS `i18n_release_approval`
(
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `scope`             VARCHAR(64)  NOT NULL DEFAULT 'default' COMMENT '发布作用域',
    `status`            VARCHAR(16)  NOT NULL COMMENT '状态：PENDING/APPROVED/REJECTED/USED/CANCELLED',
    `draft_fingerprint` VARCHAR(64)  NOT NULL COMMENT '申请时的草稿内容指纹',
    `note`              VARCHAR(500) NULL COMMENT '申请说明',
    `requested_by`      VARCHAR(64)  NOT NULL COMMENT '申请人',
    `requested_at`      DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '申请时间',
    `approved_by`       VARCHAR(64)  NULL COMMENT '审批人',
    `approved_at`       DATETIME(3)  NULL COMMENT '审批时间',
    `approval_note`     VARCHAR(500) NULL COMMENT '审批说明',
    `publish_at`        DATETIME(3)  NULL COMMENT '定时发布时间（为空表示审批后手动发布）',
    `schedule_status`   VARCHAR(16)  NULL COMMENT '定时任务状态：SCHEDULED/EXECUTED/FAILED',
    `schedule_error`    VARCHAR(500) NULL COMMENT '定时任务失败原因',
    PRIMARY KEY (`id`),
    KEY `idx_approval_scope_status` (`scope`, `status`),
    KEY `idx_approval_schedule` (`status`, `schedule_status`, `publish_at`)
) ENGINE = InnoDB COMMENT = '发布审批与定时发布';

-- 发布审批按钮权限（仅国际化管理员角色默认拥有；编辑可提交申请但不可审批）
DELETE FROM sys_menu WHERE menu_id = 2021;
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES (2021, '发布审批', 2006, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:release:approve', '', 'admin', NOW(), '', NULL, '审批发布申请与定时发布');

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES (100, 2021);
