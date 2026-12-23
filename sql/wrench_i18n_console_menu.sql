SET NAMES utf8mb4;

-- ============================================================
-- Wrench i18n 控制台菜单清理与初始化（基于控制台 sys_menu）
-- 前置：已执行 console_base.sql
-- 说明：删除已移除模块的菜单与按钮，新增“国际化管理”菜单；
--       菜单权限串占位，接口鉴权沿用登录态，不强制按钮级权限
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

-- 3. 新增国际化管理菜单（可重复执行）
DELETE FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2010;
DELETE rm FROM sys_role_menu rm JOIN sys_menu m ON rm.menu_id = m.menu_id WHERE m.menu_id BETWEEN 2000 AND 2010;

INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES
(2000, '国际化管理', 0, 0, 'i18n', NULL, '', '', 1, 0, 'M', '0', '0', '', 'international', 'admin', NOW(), '', NULL, '国际化配置与发布'),
(2001, '词条与译文', 2000, 1, 'keys', 'i18n/keys/index', '', '', 1, 0, 'C', '0', '0', 'i18n:key:list', 'edit', 'admin', NOW(), '', NULL, '词条与译文管理'),
(2002, '命名空间', 2000, 2, 'namespaces', 'i18n/namespaces/index', '', '', 1, 0, 'C', '0', '0', 'i18n:namespace:list', 'tree', 'admin', NOW(), '', NULL, '命名空间与缺词策略'),
(2003, '语言注册', 2000, 3, 'locales', 'i18n/locales/index', '', '', 1, 0, 'C', '0', '0', 'i18n:locale:list', 'language', 'admin', NOW(), '', NULL, '语言标签与回退'),
(2004, '映射集', 2000, 4, 'mappings', 'i18n/mappings/index', '', '', 1, 0, 'C', '0', '0', 'i18n:mapping:list', 'list', 'admin', NOW(), '', NULL, '枚举值到译文的映射'),
(2005, '转换规则', 2000, 5, 'rules', 'i18n/rules/index', '', '', 1, 0, 'C', '0', '0', 'i18n:rule:list', 'guide', 'admin', NOW(), '', NULL, '路由匹配与字段映射规则'),
(2006, '发布与回滚', 2000, 6, 'releases', 'i18n/releases/index', '', '', 1, 0, 'C', '0', '0', 'i18n:release:list', 'upload', 'admin', NOW(), '', NULL, '快照发布、回滚与应急总闸'),
(2007, '审计日志', 2000, 7, 'audits', 'i18n/audits/index', '', '', 1, 0, 'C', '0', '0', 'i18n:audit:list', 'log', 'admin', NOW(), '', NULL, '配置变更审计');
