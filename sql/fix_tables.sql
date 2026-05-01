-- =============================================
-- 修复表结构以匹配实体类
-- =============================================

USE `oa_system`;

-- =============================================
-- 1. 修复薪资表
-- =============================================
-- 添加缺失字段
ALTER TABLE `oa_salary` ADD COLUMN IF NOT EXISTS `income_tax` decimal(12,2) DEFAULT 0 COMMENT '个人所得税';
ALTER TABLE `oa_salary` ADD COLUMN IF NOT EXISTS `other_deduct` decimal(12,2) DEFAULT 0 COMMENT '其他扣款';
ALTER TABLE `oa_salary` ADD COLUMN IF NOT EXISTS `create_by` bigint(20) DEFAULT NULL COMMENT '创建人';
ALTER TABLE `oa_salary` ADD COLUMN IF NOT EXISTS `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标记';

-- 删除多余字段（如果存在）
ALTER TABLE `oa_salary` DROP COLUMN IF EXISTS `deduction`;
ALTER TABLE `oa_salary` DROP COLUMN IF EXISTS `insurance`;
ALTER TABLE `oa_salary` DROP COLUMN IF EXISTS `tax`;
ALTER TABLE `oa_salary` DROP COLUMN IF EXISTS `user_name`;
ALTER TABLE `oa_salary` DROP COLUMN IF EXISTS `dept_id`;

-- =============================================
-- 2. 修复消息表
-- =============================================
-- 重命名 receiver_id 为 user_id
ALTER TABLE `oa_message` CHANGE COLUMN `receiver_id` `user_id` bigint(20) NOT NULL COMMENT '接收人ID';

-- 添加删除标记
ALTER TABLE `oa_message` ADD COLUMN IF NOT EXISTS `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标记';

-- 删除 content 字段（实体类中使用的是 bizType/bizId 来关联内容）
-- ALTER TABLE `oa_message` DROP COLUMN IF EXISTS `content`;

-- =============================================
-- 完成
-- =============================================
SELECT '表结构修复完成！' AS message;
