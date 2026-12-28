SET NAMES utf8mb4;

-- V7：彻底移除部门、岗位与按部门数据权限（控制台不提供组织维护，用户/角色/登录不再依赖部门）
DROP TABLE IF EXISTS `sys_user_post`;
DROP TABLE IF EXISTS `sys_role_dept`;
DROP TABLE IF EXISTS `sys_post`;
DROP TABLE IF EXISTS `sys_dept`;

ALTER TABLE `sys_user` DROP COLUMN `dept_id`;
ALTER TABLE `sys_role` DROP COLUMN `data_scope`, DROP COLUMN `dept_check_strictly`;
ALTER TABLE `sys_oper_log` DROP COLUMN `dept_name`;
