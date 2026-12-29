-- 转换模拟器菜单图标修正：前端内嵌 svg 图标集中没有 debug，改用 bug
UPDATE sys_menu SET icon = 'bug' WHERE menu_id = 2009;
