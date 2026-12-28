SET NAMES utf8mb4;

-- V6：移除遗留的若依代码生成器表（控制台未保留代码生成模块，代码与菜单均已删除）
DROP TABLE IF EXISTS `gen_table_column`;
DROP TABLE IF EXISTS `gen_table`;
