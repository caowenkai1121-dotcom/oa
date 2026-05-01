-- 文件管理功能升级脚本
-- 执行此脚本前请备份数据

-- 1. 为 oa_file 表添加缺失字段
ALTER TABLE `oa_file` ADD COLUMN IF NOT EXISTS `file_ext` varchar(20) DEFAULT NULL COMMENT '文件扩展名' AFTER `file_type`;
ALTER TABLE `oa_file` ADD COLUMN IF NOT EXISTS `owner_name` varchar(50) DEFAULT NULL COMMENT '所有者姓名' AFTER `owner_id`;

-- 2. 创建文件版本表
CREATE TABLE IF NOT EXISTS `oa_file_version` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '版本ID',
  `file_id` bigint(20) NOT NULL COMMENT '文件ID',
  `version` int(11) NOT NULL COMMENT '版本号',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小',
  `user_id` bigint(20) NOT NULL COMMENT '上传者ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '上传者姓名',
  `remark` varchar(200) DEFAULT NULL COMMENT '版本说明',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_file_id` (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件版本表';

-- 3. 创建文件分享表
CREATE TABLE IF NOT EXISTS `oa_file_share` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分享ID',
  `file_id` bigint(20) NOT NULL COMMENT '文件ID',
  `share_code` varchar(20) DEFAULT NULL COMMENT '分享码',
  `user_id` bigint(20) NOT NULL COMMENT '分享者ID',
  `target_user_id` bigint(20) DEFAULT NULL COMMENT '目标用户ID',
  `permission` tinyint(1) DEFAULT 1 COMMENT '权限：1仅查看 2可编辑',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `password` varchar(20) DEFAULT NULL COMMENT '访问密码',
  `view_count` int(11) DEFAULT 0 COMMENT '查看次数',
  `download_count` int(11) DEFAULT 0 COMMENT '下载次数',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0已失效 1有效',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_share_code` (`share_code`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_target_user_id` (`target_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件分享表';

-- 4. 从现有文件更新 owner_name
UPDATE `oa_file` f
SET f.`owner_name` = (SELECT u.`real_name` FROM `sys_user` u WHERE u.`id` = f.`owner_id`)
WHERE f.`owner_name` IS NULL;

-- 5. 从文件名提取扩展名
UPDATE `oa_file`
SET `file_ext` = SUBSTRING_INDEX(`file_name`, '.', -1)
WHERE `file_ext` IS NULL AND `file_name` LIKE '%.%';
