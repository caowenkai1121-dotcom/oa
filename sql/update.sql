-- =============================================
-- 补充SQL - 新增模块表结构
-- 执行时间：2026
-- =============================================

USE `oa_system`;

-- =============================================
-- 1. 薪资表更新（添加新字段）
-- =============================================
ALTER TABLE `oa_salary` ADD COLUMN `social_insurance` decimal(12,2) DEFAULT 0 COMMENT '社保扣款' AFTER `deduction`;
ALTER TABLE `oa_salary` ADD COLUMN `housing_fund` decimal(12,2) DEFAULT 0 COMMENT '公积金扣款' AFTER `social_insurance`;
ALTER TABLE `oa_salary` ADD COLUMN `income_tax` decimal(12,2) DEFAULT 0 COMMENT '个人所得税' AFTER `housing_fund`;
ALTER TABLE `oa_salary` ADD COLUMN `other_deduct` decimal(12,2) DEFAULT 0 COMMENT '其他扣款' AFTER `income_tax`;
ALTER TABLE `oa_salary` ADD COLUMN `create_by` bigint(20) DEFAULT NULL COMMENT '创建人' AFTER `remark`;
ALTER TABLE `oa_salary` ADD COLUMN `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标记' AFTER `update_time`;
ALTER TABLE `oa_salary` DROP COLUMN `user_name`;
ALTER TABLE `oa_salary` DROP COLUMN `dept_id`;
ALTER TABLE `oa_salary` DROP COLUMN `deduction`;
ALTER TABLE `oa_salary` DROP COLUMN `insurance`;
ALTER TABLE `oa_salary` DROP COLUMN `tax`;

-- =============================================
-- 2. 培训参与者表
-- =============================================
DROP TABLE IF EXISTS `oa_training_participant`;
CREATE TABLE `oa_training_participant` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `training_id` bigint(20) NOT NULL COMMENT '培训ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '用户姓名',
  `sign_status` tinyint(1) DEFAULT 0 COMMENT '签到状态：0-未签到 1-已签到',
  `sign_time` datetime DEFAULT NULL COMMENT '签到时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_training_user` (`training_id`, `user_id`),
  KEY `idx_training_id` (`training_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训参与者表';

-- 更新培训表
ALTER TABLE `oa_training` ADD COLUMN `attachments` varchar(1000) DEFAULT NULL COMMENT '附件' AFTER `end_time`;
ALTER TABLE `oa_training` ADD COLUMN `create_by` bigint(20) DEFAULT NULL COMMENT '创建人' AFTER `attachments`;
ALTER TABLE `oa_training` DROP COLUMN `organizer_id`;
ALTER TABLE `oa_training` DROP COLUMN `participant_ids`;

-- =============================================
-- 3. 发票表更新
-- =============================================
ALTER TABLE `oa_invoice` ADD COLUMN `attachment` varchar(500) DEFAULT NULL COMMENT '附件路径' AFTER `invoice_date`;
ALTER TABLE `oa_invoice` ADD COLUMN `remark` varchar(500) DEFAULT NULL COMMENT '备注' AFTER `attachment`;
ALTER TABLE `oa_invoice` ADD COLUMN `upload_by` bigint(20) DEFAULT NULL COMMENT '上传人' AFTER `remark`;
ALTER TABLE `oa_invoice` ADD COLUMN `audit_by` bigint(20) DEFAULT NULL COMMENT '审核人' AFTER `upload_by`;
ALTER TABLE `oa_invoice` ADD COLUMN `audit_time` datetime DEFAULT NULL COMMENT '审核时间' AFTER `audit_by`;
ALTER TABLE `oa_invoice` ADD COLUMN `audit_remark` varchar(500) DEFAULT NULL COMMENT '审核意见' AFTER `audit_time`;
ALTER TABLE `oa_invoice` ADD COLUMN `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标记' AFTER `update_time`;
ALTER TABLE `oa_invoice` DROP COLUMN `tax_amount`;
ALTER TABLE `oa_invoice` DROP COLUMN `seller`;
ALTER TABLE `oa_invoice` DROP COLUMN `buyer`;
ALTER TABLE `oa_invoice` DROP COLUMN `file_path`;
ALTER TABLE `oa_invoice` DROP COLUMN `submitter_id`;

-- =============================================
-- 4. 台账表（重命名和更新）
-- =============================================
DROP TABLE IF EXISTS `oa_ledger`;
CREATE TABLE `oa_ledger` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `business_date` date NOT NULL COMMENT '业务日期',
  `business_type` tinyint(1) NOT NULL COMMENT '业务类型：1-收入 2-支出',
  `category` varchar(50) DEFAULT NULL COMMENT '业务分类',
  `summary` varchar(200) DEFAULT NULL COMMENT '摘要',
  `amount` decimal(12,2) NOT NULL COMMENT '金额',
  `counterparty` varchar(200) DEFAULT NULL COMMENT '收款/付款方',
  `ref_no` varchar(100) DEFAULT NULL COMMENT '关联单据号',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `attachment` varchar(500) DEFAULT NULL COMMENT '附件',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_business_date` (`business_date`),
  KEY `idx_business_type` (`business_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务台账表';

-- =============================================
-- 5. 消息表更新
-- =============================================
ALTER TABLE `oa_message` CHANGE COLUMN `receiver_id` `user_id` bigint(20) NOT NULL COMMENT '接收人ID';
ALTER TABLE `oa_message` ADD COLUMN `title` varchar(200) DEFAULT NULL COMMENT '消息标题' AFTER `user_id`;
ALTER TABLE `oa_message` ADD COLUMN `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标记' AFTER `create_time`;
ALTER TABLE `oa_message` DROP COLUMN `content`;

-- =============================================
-- 6. 审批任务表
-- =============================================
DROP TABLE IF EXISTS `oa_approval_task`;
CREATE TABLE `oa_approval_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `business_type` varchar(50) NOT NULL COMMENT '业务类型',
  `business_id` bigint(20) NOT NULL COMMENT '业务ID',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `title` varchar(200) DEFAULT NULL COMMENT '申请标题',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0-待审批 1-已通过 2-已拒绝',
  `approver_id` bigint(20) DEFAULT NULL COMMENT '审批人ID',
  `approver_name` varchar(50) DEFAULT NULL COMMENT '审批人姓名',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_business` (`business_type`, `business_id`),
  KEY `idx_applicant` (`applicant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批任务表';

-- =============================================
-- 完成
-- =============================================
SELECT '补充表结构更新完成！' AS message;
