-- =============================================
-- 安全补充SQL - 新增模块表结构
-- 使用 IF NOT EXISTS 或先删除再创建
-- =============================================

USE `oa_system`;

-- =============================================
-- 1. 培训参与者表（先删除再创建）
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

-- =============================================
-- 2. 审批任务表（先删除再创建）
-- =============================================
DROP TABLE IF EXISTS `oa_approval_task`;
CREATE TABLE `oa_approval_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `business_type` varchar(50) NOT NULL COMMENT '业务类型',
  `business_id` bigint(20) NOT NULL COMMENT '业务ID',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `title` varchar(200) DEFAULT NULL COMMENT '申请标题',
  `task_status` tinyint(1) DEFAULT 0 COMMENT '状态：0-待审批 1-已通过 2-已拒绝',
  `action` tinyint(1) DEFAULT NULL COMMENT '操作：1-通过 2-拒绝',
  `approver_id` bigint(20) DEFAULT NULL COMMENT '审批人ID',
  `approver_name` varchar(50) DEFAULT NULL COMMENT '审批人姓名',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_business` (`business_type`, `business_id`),
  KEY `idx_applicant` (`applicant_id`),
  KEY `idx_task_status` (`task_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批任务表';

-- =============================================
-- 3. 台账表（先删除再创建）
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
-- 4. 检查并添加缺失的字段
-- =============================================

-- 检查 oa_training 表
SET @dbname = DATABASE();
SET @tablename = 'oa_training';

-- 添加 attachments 字段
SET @columnname = 'attachments';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` varchar(1000) DEFAULT NULL COMMENT ''附件'' AFTER `end_time`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 添加 create_by 字段
SET @columnname = 'create_by';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` bigint(20) DEFAULT NULL COMMENT ''创建人'' AFTER `attachments`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 检查 oa_invoice 表
SET @tablename = 'oa_invoice';

-- 添加 attachment 字段
SET @columnname = 'attachment';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` varchar(500) DEFAULT NULL COMMENT ''附件路径'' AFTER `invoice_date`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 添加 remark 字段
SET @columnname = 'remark';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` varchar(500) DEFAULT NULL COMMENT ''备注'' AFTER `attachment`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 添加 upload_by 字段
SET @columnname = 'upload_by';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` bigint(20) DEFAULT NULL COMMENT ''上传人'' AFTER `remark`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 添加 audit_by 字段
SET @columnname = 'audit_by';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` bigint(20) DEFAULT NULL COMMENT ''审核人'' AFTER `upload_by`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 添加 audit_time 字段
SET @columnname = 'audit_time';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` datetime DEFAULT NULL COMMENT ''审核时间'' AFTER `audit_by`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 添加 audit_remark 字段
SET @columnname = 'audit_remark';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` varchar(500) DEFAULT NULL COMMENT ''审核意见'' AFTER `audit_time`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 添加 deleted 字段
SET @columnname = 'deleted';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = @dbname AND TABLE_NAME = @tablename AND COLUMN_NAME = @columnname) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE `', @tablename, '` ADD COLUMN `', @columnname, '` tinyint(1) DEFAULT 0 COMMENT ''删除标记'' AFTER `update_time`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- =============================================
-- 完成
-- =============================================
SELECT '表结构更新完成！' AS message;
