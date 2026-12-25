SET NAMES utf8mb4;

-- V4：首次登录强制修改初始密码
-- 种子账号仍使用默认密码（未改过）时清空 pwd_update_date，登录后必须改密才能使用其他接口；
-- 管理员在用户管理中重置密码也由业务逻辑清空该字段，用户下次登录需重设密码。
UPDATE sys_user
SET pwd_update_date = NULL
WHERE user_name IN ('admin', 'ry')
  AND password = '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2'
  AND pwd_update_date IS NOT NULL;
