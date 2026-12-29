SET NAMES utf8mb4;

-- V12：预设角色与演示账号（国际化管理员 / 国际化编辑 / 国际化译员）
-- 角色与菜单权限可重复执行；演示账号默认密码 admin123，登录后请及时修改

INSERT INTO sys_role (role_id, role_name, role_key, role_sort, menu_check_strictly, status, del_flag, create_by, create_time, update_by, update_time, remark)
VALUES
(100, '国际化管理员', 'i18n_admin', 3, 1, '0', '0', 'admin', NOW(), '', NULL, '国际化全部权限'),
(101, '国际化编辑', 'i18n_editor', 4, 1, '0', '0', 'admin', NOW(), '', NULL, '配置维护与发布回滚，不含应急总闸与作用域编辑'),
(102, '国际化译员', 'i18n_translator', 5, 1, '0', '0', 'admin', NOW(), '', NULL, '查看词条并维护/审校译文，可使用协作与转换模拟器')
ON DUPLICATE KEY UPDATE
  role_name = VALUES(role_name), role_key = VALUES(role_key), role_sort = VALUES(role_sort),
  status = '0', del_flag = '0', remark = VALUES(remark);

DELETE FROM sys_role_menu WHERE role_id IN (100, 101, 102);

-- 国际化管理员：国际化管理全部菜单与按钮
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 100, menu_id FROM sys_menu WHERE menu_id IN (
  2000, 2001, 2002, 2003, 2004, 2005, 2006, 2007, 2008, 2009,
  2010, 2011, 2012, 2013, 2014, 2015, 2016, 2017, 2018, 2019, 2020, 2021,
  2040, 2041, 2042, 2043, 2050, 2051);

-- 国际化编辑：可查看全部、编辑配置、校验/发布/回滚与审批提交；不含应急总闸、发布审批与作用域编辑
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 101, menu_id FROM sys_menu WHERE menu_id IN (
  2000, 2001, 2002, 2003, 2004, 2005, 2006, 2007, 2008, 2009,
  2010, 2011, 2012, 2013, 2014, 2015, 2016, 2017, 2018, 2020,
  2040, 2041, 2042, 2043, 2050);

-- 国际化译员：查看词条/命名空间/语言，维护与审校译文，协作与转换模拟器
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 102, menu_id FROM sys_menu WHERE menu_id IN (
  2000, 2001, 2002, 2003, 2009, 2011, 2012, 2040, 2041, 2042, 2043);

-- 演示账号（密码 admin123 的 BCrypt；pwd_update_date 非空，登录后无需强制改密）
INSERT INTO sys_user (user_name, nick_name, user_type, email, phonenumber, sex, avatar,
                      password, status, del_flag, pwd_update_date, create_by, create_time, remark)
SELECT 'i18n_admin', '国际化管理员', '00', 'i18n_admin@example.com', '', '0', '',
       '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NOW(), 'admin', NOW(), '预设角色：国际化管理员'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'i18n_admin');

INSERT INTO sys_user (user_name, nick_name, user_type, email, phonenumber, sex, avatar,
                      password, status, del_flag, pwd_update_date, create_by, create_time, remark)
SELECT 'i18n_editor', '国际化编辑', '00', 'i18n_editor@example.com', '', '0', '',
       '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NOW(), 'admin', NOW(), '预设角色：国际化编辑'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'i18n_editor');

INSERT INTO sys_user (user_name, nick_name, user_type, email, phonenumber, sex, avatar,
                      password, status, del_flag, pwd_update_date, create_by, create_time, remark)
SELECT 'i18n_translator', '国际化译员', '00', 'i18n_translator@example.com', '', '0', '',
       '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', NOW(), 'admin', NOW(), '预设角色：国际化译员'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE user_name = 'i18n_translator');

UPDATE sys_user
SET password = '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2',
    status = '0', del_flag = '0',
    pwd_update_date = IFNULL(pwd_update_date, NOW()),
    update_by = 'admin', update_time = NOW()
WHERE user_name IN ('i18n_admin', 'i18n_editor', 'i18n_translator');

DELETE ur FROM sys_user_role ur
JOIN sys_user u ON u.user_id = ur.user_id
WHERE u.user_name IN ('i18n_admin', 'i18n_editor', 'i18n_translator');

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.user_id, r.role_id
FROM sys_user u
JOIN sys_role r ON r.role_key = CASE u.user_name
    WHEN 'i18n_admin' THEN 'i18n_admin'
    WHEN 'i18n_editor' THEN 'i18n_editor'
    ELSE 'i18n_translator' END
WHERE u.user_name IN ('i18n_admin', 'i18n_editor', 'i18n_translator');
