-- 升级用户表，添加岗位名称字段
ALTER TABLE `sys_user` ADD COLUMN `position_name` varchar(50) DEFAULT NULL COMMENT '岗位名称' AFTER `position_id`;
