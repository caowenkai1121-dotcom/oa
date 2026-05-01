-- 添加在线用户菜单权限
-- 如果权限ID 9 已被占用，请先检查并调整ID

-- 1. 添加在线用户权限菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`)
SELECT 9, 1, '在线用户', 'system:monitor', 1, '/system/monitor/online', 'system/monitor/online', 'el-icon-user', 8, 1, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `sys_permission` WHERE `id` = 9);

-- 2. 为超级管理员(role_id=1)分配在线用户权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, 9 FROM DUAL WHERE EXISTS (SELECT 1 FROM `sys_permission` WHERE `id` = 9);

-- 3. 为管理员(role_id=2)分配在线用户权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, 9 FROM DUAL WHERE EXISTS (SELECT 1 FROM `sys_permission` WHERE `id` = 9);

-- 验证
SELECT '在线用户权限添加完成' AS message;
SELECT * FROM `sys_permission` WHERE `permission_code` = 'system:monitor';
