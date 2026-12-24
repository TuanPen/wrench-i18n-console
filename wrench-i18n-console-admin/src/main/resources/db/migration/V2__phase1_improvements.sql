SET NAMES utf8mb4;

-- V2 第一阶段增量：缺失词条统计表、转换模拟样例表、菜单与角色权限更新（可重复执行）

-- 12. 线上缺失词条统计
CREATE TABLE IF NOT EXISTS `i18n_missing_key_stat`
(
    `namespace`     VARCHAR(64)  NOT NULL COMMENT '命名空间',
    `key_name`      VARCHAR(191) NOT NULL COMMENT '词条完整 key',
    `locale`        VARCHAR(32)  NOT NULL COMMENT '请求语言',
    `missing_count` BIGINT       NOT NULL DEFAULT 0 COMMENT '累计缺失次数',
    `first_seen`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '首次出现时间',
    `last_seen`     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '最近出现时间',
    PRIMARY KEY (`namespace`, `key_name`, `locale`),
    KEY `idx_missing_count` (`missing_count`)
) ENGINE = InnoDB COMMENT = '线上缺失词条统计';

-- 13. 转换模拟调试样例
CREATE TABLE IF NOT EXISTS `i18n_simulate_sample`
(
    `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`                VARCHAR(100) NOT NULL COMMENT '样例名称',
    `route`               VARCHAR(255) NOT NULL DEFAULT '' COMMENT '模拟路由',
    `content_type`        VARCHAR(128) NOT NULL DEFAULT 'application/json' COMMENT '响应内容类型',
    `locale`              VARCHAR(32)  NULL COMMENT '显式语言',
    `accept_language`     VARCHAR(128) NULL COMMENT 'Accept-Language',
    `user_locale`         VARCHAR(32)  NULL COMMENT '用户偏好语言',
    `cookie_locale`       VARCHAR(32)  NULL COMMENT 'Cookie 语言',
    `route_default_locale` VARCHAR(32) NULL COMMENT '路由默认语言',
    `opt_out`             TINYINT      NOT NULL DEFAULT 0 COMMENT '是否跳过转换',
    `body`                MEDIUMTEXT   NOT NULL COMMENT '示例响应体',
    `created_by`          VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time`         DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '转换模拟调试样例';


SET NAMES utf8mb4;

-- ============================================================
-- Wrench i18n 控制台菜单清理与初始化（基于控制台 sys_menu）
-- 前置：已执行 console_base.sql
-- 说明：删除已移除模块的菜单与按钮，新增“国际化管理”菜单、按钮权限与三个预设角色
-- ============================================================

-- 1. 删除已移除模块的菜单（部门/岗位/字典/参数/通知/监控/工具/官网）
DELETE FROM sys_menu WHERE menu_id IN (
  2, 3, 4,
  103, 104, 105, 106, 107,
  109, 110, 111, 112, 113, 114,
  115, 116, 117
);
DELETE FROM sys_menu WHERE parent_id IN (
  2, 3, 4,
  103, 104, 105, 106, 107,
  109, 110, 111, 112, 113, 114,
  115, 116, 117
);
DELETE rm FROM sys_role_menu rm LEFT JOIN sys_menu m ON rm.menu_id = m.menu_id WHERE m.menu_id IS NULL;

-- 2. 调整顶级菜单顺序：国际化管理在第一位
UPDATE sys_menu SET order_num = 1 WHERE menu_id = 1;
UPDATE sys_menu SET order_num = 2 WHERE menu_id = 108;

-- 3. 新增国际化管理菜单与按钮权限（可重复执行）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2030;
DELETE rm FROM sys_role_menu rm JOIN sys_menu m ON rm.menu_id = m.menu_id WHERE m.menu_id BETWEEN 2000 AND 2030;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES
(2000, '国际化管理', 0, 0, 'i18n', NULL, '', '', 1, 0, 'M', '0', '0', '', 'international', 'admin', NOW(), '', NULL, '国际化配置与发布'),
(2001, '词条与译文', 2000, 1, 'keys', 'i18n/keys/index', '', '', 1, 0, 'C', '0', '0', 'i18n:key:list', 'edit', 'admin', NOW(), '', NULL, '词条与译文管理'),
(2002, '命名空间', 2000, 2, 'namespaces', 'i18n/namespaces/index', '', '', 1, 0, 'C', '0', '0', 'i18n:namespace:list', 'tree', 'admin', NOW(), '', NULL, '命名空间与缺词策略'),
(2003, '语言注册', 2000, 3, 'locales', 'i18n/locales/index', '', '', 1, 0, 'C', '0', '0', 'i18n:locale:list', 'language', 'admin', NOW(), '', NULL, '语言标签与回退'),
(2004, '映射集', 2000, 4, 'mappings', 'i18n/mappings/index', '', '', 1, 0, 'C', '0', '0', 'i18n:mapping:list', 'list', 'admin', NOW(), '', NULL, '枚举值到译文的映射'),
(2005, '转换规则', 2000, 5, 'rules', 'i18n/rules/index', '', '', 1, 0, 'C', '0', '0', 'i18n:rule:list', 'guide', 'admin', NOW(), '', NULL, '路由匹配与字段映射规则'),
(2006, '发布与回滚', 2000, 6, 'releases', 'i18n/releases/index', '', '', 1, 0, 'C', '0', '0', 'i18n:release:list', 'upload', 'admin', NOW(), '', NULL, '快照发布、回滚与应急总闸'),
(2007, '审计日志', 2000, 7, 'audits', 'i18n/audits/index', '', '', 1, 0, 'C', '0', '0', 'i18n:audit:list', 'log', 'admin', NOW(), '', NULL, '配置变更审计'),
(2008, '缺失词条', 2000, 8, 'missing', 'i18n/missing/index', '', '', 1, 0, 'C', '0', '0', 'i18n:missing:list', 'question', 'admin', NOW(), '', NULL, '线上缺失词条统计'),
(2009, '转换模拟器', 2000, 9, 'simulate', 'i18n/simulate/index', '', '', 1, 0, 'C', '0', '0', 'i18n:simulate:run', 'debug', 'admin', NOW(), '', NULL, '调试转换规则与译文'),

(2010, '词条编辑', 2001, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:key:edit', '', 'admin', NOW(), '', NULL, ''),
(2011, '译文编辑', 2001, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:translation:edit', '', 'admin', NOW(), '', NULL, ''),
(2012, '译文审校', 2001, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:translation:review', '', 'admin', NOW(), '', NULL, ''),
(2013, '命名空间编辑', 2002, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:namespace:edit', '', 'admin', NOW(), '', NULL, ''),
(2014, '语言编辑', 2003, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:locale:edit', '', 'admin', NOW(), '', NULL, ''),
(2015, '映射集编辑', 2004, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:mapping:edit', '', 'admin', NOW(), '', NULL, ''),
(2016, '规则编辑', 2005, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:rule:edit', '', 'admin', NOW(), '', NULL, ''),
(2017, '发布与校验', 2006, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:release:publish', '', 'admin', NOW(), '', NULL, ''),
(2018, '版本回滚', 2006, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:release:rollback', '', 'admin', NOW(), '', NULL, ''),
(2019, '应急总闸', 2006, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:release:emergency', '', 'admin', NOW(), '', NULL, ''),
(2020, '词条导入导出', 2001, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'i18n:key:import', '', 'admin', NOW(), '', NULL, '');

-- 4. 预设国际化角色：管理员 / 编辑 / 译员（固定角色 ID，可重复执行）
INSERT INTO sys_role (role_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
VALUES
(100, '国际化管理员', 'i18n_admin', 3, '1', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '国际化全部权限'),
(101, '国际化编辑', 'i18n_editor', 4, '1', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '配置维护与发布，不含应急总闸'),
(102, '国际化译员', 'i18n_translator', 5, '1', 1, 1, '0', '0', 'admin', NOW(), '', NULL, '查看词条并维护/审校译文')
ON DUPLICATE KEY UPDATE
  role_name = VALUES(role_name), role_key = VALUES(role_key), role_sort = VALUES(role_sort),
  status = '0', del_flag = '0', remark = VALUES(remark);

DELETE FROM sys_role_menu WHERE role_id IN (100, 101, 102);

-- 国际化管理员：全部菜单与按钮
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 100, menu_id FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2009 OR menu_id BETWEEN 2010 AND 2020;

-- 国际化编辑：查看全部、维护配置与发布回滚，不含应急总闸
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 101, menu_id FROM sys_menu WHERE menu_id IN (2000, 2001, 2002, 2003, 2004, 2005, 2006, 2007, 2008, 2009,
    2010, 2011, 2012, 2013, 2014, 2015, 2016, 2017, 2018, 2020);

-- 国际化译员：查看词条/命名空间/语言，维护与审校译文，可使用转换模拟器
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 102, menu_id FROM sys_menu WHERE menu_id IN (2000, 2001, 2002, 2003, 2009, 2011, 2012);
