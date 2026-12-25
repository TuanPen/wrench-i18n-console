SET NAMES utf8mb4;

-- V5：翻译协作（术语库/审校任务）、多作用域发布、词条常量与权限菜单

CREATE TABLE IF NOT EXISTS `i18n_scope`
(
    `scope`          VARCHAR(64)  NOT NULL COMMENT '作用域标识（品牌/租户/环境）',
    `name`           VARCHAR(128) NOT NULL DEFAULT '' COMMENT '作用域名称',
    `description`    VARCHAR(500) NOT NULL DEFAULT '' COMMENT '说明',
    `default_locale` VARCHAR(35)  NOT NULL DEFAULT 'zh-CN' COMMENT '作用域默认语言',
    `enabled`        TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用：1=启用，0=停用',
    `created_by`     VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `updated_by`     VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`scope`)
) ENGINE = InnoDB COMMENT = '发布作用域';

INSERT IGNORE INTO `i18n_scope` (`scope`, `name`, `description`, `default_locale`, `enabled`, `created_by`, `create_time`)
VALUES ('default', '默认作用域', '全局默认品牌/环境', 'zh-CN', 1, 'system', NOW(3));

ALTER TABLE `i18n_release`
    ADD COLUMN `scope` VARCHAR(64) NOT NULL DEFAULT 'default' COMMENT '所属发布作用域' AFTER `version`,
    ADD KEY `idx_release_scope` (`scope`, `version`);

CREATE TABLE IF NOT EXISTS `i18n_glossary`
(
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace`    VARCHAR(64)  NOT NULL COMMENT '所属命名空间',
    `source_term`  VARCHAR(255) NOT NULL COMMENT '源术语（默认语言）',
    `locale`       VARCHAR(35)  NOT NULL COMMENT '目标语言',
    `target_term`  VARCHAR(255) NOT NULL COMMENT '目标术语',
    `preferred`    TINYINT      NOT NULL DEFAULT 1 COMMENT '是否优选术语：1=发布校验要求译文包含；0=仅参考',
    `description`  VARCHAR(500) NOT NULL DEFAULT '' COMMENT '说明',
    `created_by`   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `updated_by`   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time`  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_glossary_ns_locale` (`namespace`, `locale`)
) ENGINE = InnoDB COMMENT = '术语库';

CREATE TABLE IF NOT EXISTS `i18n_review_task`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title`       VARCHAR(255) NOT NULL COMMENT '任务标题',
    `namespace`   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '命名空间（可空）',
    `locale`      VARCHAR(35)  NOT NULL DEFAULT '' COMMENT '语言（可空）',
    `assignee`    VARCHAR(64)  NOT NULL COMMENT '负责人（登录用户名）',
    `status`      VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/DONE/CANCELLED',
    `due_date`    DATETIME(3)  NULL COMMENT '截止时间',
    `note`        VARCHAR(500) NOT NULL DEFAULT '' COMMENT '任务说明',
    `created_by`  VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `updated_by`  VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '更新人',
    `update_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_review_task_assignee` (`assignee`, `status`)
) ENGINE = InnoDB COMMENT = '审校任务';

-- 菜单与按钮权限（可重复执行）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2040 AND 2060;
DELETE rm FROM sys_role_menu rm JOIN sys_menu m ON rm.menu_id = m.menu_id WHERE m.menu_id BETWEEN 2040 AND 2060;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES
(2040, '翻译协作', 2000, 10, 'collab', 'i18n/collab/index', '', '', 1, 0, 'C', '0', '0', 'i18n:collab:view', 'people', 'admin', NOW(), '', NULL, '术语库、翻译记忆、机翻与审校任务'),
(2041, '术语库编辑', 2040, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:collab:edit', '', 'admin', NOW(), '', NULL, ''),
(2042, '机翻调用', 2040, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:collab:mt', '', 'admin', NOW(), '', NULL, ''),
(2043, '审校任务管理', 2040, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:collab:task', '', 'admin', NOW(), '', NULL, ''),
(2050, '发布作用域', 2000, 11, 'scopes', 'i18n/scopes/index', '', '', 1, 0, 'C', '0', '0', 'i18n:scope:list', 'build', 'admin', NOW(), '', NULL, '多品牌/租户发布作用域'),
(2051, '作用域编辑', 2050, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:scope:edit', '', 'admin', NOW(), '', NULL, '');

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 100, menu_id FROM sys_menu WHERE menu_id BETWEEN 2040 AND 2060;

INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(101, 2040), (101, 2041), (101, 2042), (101, 2043), (101, 2050),
(102, 2040), (102, 2041), (102, 2042), (102, 2043);
