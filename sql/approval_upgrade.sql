-- =============================================
-- 企业OA系统审批流程升级脚本
-- 版本：2.0
-- 说明：增强审批流程功能，支持会签、或签、加签、转交等高级功能
-- =============================================

USE `oa_system`;

-- =============================================
-- 一、修改现有表结构
-- =============================================

-- 1. 审批流程表（增强）
ALTER TABLE `oa_approval_flow`
  ADD COLUMN `flow_config` TEXT COMMENT '流程配置JSON' AFTER `description`,
  ADD COLUMN `form_config` TEXT COMMENT '表单配置JSON' AFTER `flow_config`,
  ADD COLUMN `version` INT DEFAULT 1 COMMENT '版本号' AFTER `form_config`;

-- 2. 审批节点表（增强）
ALTER TABLE `oa_approval_node`
  ADD COLUMN `node_mode` TINYINT DEFAULT 1 COMMENT '节点模式：1单人审批 2会签 3或签 4依次审批 5抄送' AFTER `node_type`,
  ADD COLUMN `pass_condition` VARCHAR(50) DEFAULT 'ALL' COMMENT '通过条件：ALL全部通过 ANY任意通过 PERCENT百分比' AFTER `node_mode`,
  ADD COLUMN `pass_percent` INT DEFAULT 100 COMMENT '通过百分比（当pass_condition=PERCENT时）' AFTER `pass_condition`,
  ADD COLUMN `auto_approve` TINYINT DEFAULT 0 COMMENT '自动审批：0否 1申请人为审批人自动通过 2发起人为审批人自动跳过' AFTER `auto_pass`,
  ADD COLUMN `condition_expr` VARCHAR(500) DEFAULT NULL COMMENT '条件表达式JSON' AFTER `auto_approve`,
  ADD COLUMN `timeout_action` TINYINT DEFAULT 0 COMMENT '超时动作：0无动作 1自动通过 2自动拒绝 3转交上级' AFTER `timeout_hours`;

-- 3. 审批记录表（增强）
ALTER TABLE `oa_approval_record`
  ADD COLUMN `flow_id` BIGINT COMMENT '流程ID' AFTER `business_id`,
  ADD COLUMN `flow_name` VARCHAR(100) COMMENT '流程名称' AFTER `flow_id`,
  ADD COLUMN `current_node_ids` VARCHAR(500) COMMENT '当前节点ID列表（JSON）' AFTER `current_node`,
  ADD COLUMN `form_data` TEXT COMMENT '表单数据JSON' AFTER `content`,
  ADD COLUMN `submit_time` DATETIME COMMENT '提交时间' AFTER `create_time`;

-- 4. 审批流转日志表（增强）
ALTER TABLE `oa_approval_log`
  ADD COLUMN `from_node_id` BIGINT COMMENT '来源节点ID' AFTER `node_name`,
  ADD COLUMN `to_node_id` BIGINT COMMENT '目标节点ID' AFTER `from_node_id`,
  ADD COLUMN `delegate_from_id` BIGINT COMMENT '转交来源用户ID' AFTER `operator_name`,
  ADD COLUMN `delegate_to_id` BIGINT COMMENT '转交目标用户ID' AFTER `delegate_from_id`,
  ADD COLUMN `delegate_to_name` VARCHAR(50) COMMENT '转交目标用户姓名' AFTER `delegate_to_id`,
  ADD COLUMN `extra_data` TEXT COMMENT '额外数据JSON' AFTER `opinion`,
  ADD COLUMN `attachment` VARCHAR(500) COMMENT '附件' AFTER `extra_data`;

-- =============================================
-- 二、新增表
-- =============================================

-- 5. 审批任务表（新增）- 核心表，记录每个审批人的待办任务
DROP TABLE IF EXISTS `oa_approval_task`;
CREATE TABLE `oa_approval_task` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
  `record_id` BIGINT NOT NULL COMMENT '审批记录ID',
  `node_id` BIGINT NOT NULL COMMENT '节点ID',
  `node_name` VARCHAR(50) COMMENT '节点名称',
  `user_id` BIGINT NOT NULL COMMENT '审批人ID',
  `user_name` VARCHAR(50) COMMENT '审批人姓名',
  `task_type` TINYINT DEFAULT 1 COMMENT '任务类型：1审批 2抄送 3加签',
  `task_status` TINYINT DEFAULT 0 COMMENT '任务状态：0待处理 1已处理 2已转交 3已取消',
  `action` TINYINT COMMENT '操作：1同意 2拒绝 3退回 4转交 5加签 6评论',
  `opinion` VARCHAR(500) COMMENT '审批意见',
  `delegate_from_id` BIGINT COMMENT '转交来源用户ID',
  `delegate_from_name` VARCHAR(50) COMMENT '转交来源用户姓名',
  `sort_order` INT DEFAULT 0 COMMENT '排序（依次审批时使用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `finish_time` DATETIME COMMENT '完成时间',
  KEY `idx_record_id` (`record_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`task_status`),
  KEY `idx_record_node` (`record_id`, `node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批任务表';

-- 6. 流程模板表（新增）- 预定义的流程模板
DROP TABLE IF EXISTS `oa_flow_template`;
CREATE TABLE `oa_flow_template` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模板ID',
  `template_name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `template_code` VARCHAR(50) NOT NULL COMMENT '模板编码',
  `business_type` VARCHAR(50) NOT NULL COMMENT '业务类型：LEAVE/OVERTIME/TRAVEL/EXPENSE/PURCHASE',
  `description` VARCHAR(200) COMMENT '描述',
  `flow_config` TEXT COMMENT '流程配置JSON',
  `form_config` TEXT COMMENT '表单配置JSON',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认模板',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0 COMMENT '是否删除',
  UNIQUE KEY `uk_template_code` (`template_code`),
  KEY `idx_business_type` (`business_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流程模板表';

-- 7. 审批评论表（新增）
DROP TABLE IF EXISTS `oa_approval_comment`;
CREATE TABLE `oa_approval_comment` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID',
  `record_id` BIGINT NOT NULL COMMENT '审批记录ID',
  `user_id` BIGINT NOT NULL COMMENT '评论人ID',
  `user_name` VARCHAR(50) COMMENT '评论人姓名',
  `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
  `attachment` VARCHAR(500) COMMENT '附件',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批评论表';

-- 8. 审批委托表（新增）- 设置代理人
DROP TABLE IF EXISTS `oa_approval_delegate`;
CREATE TABLE `oa_approval_delegate` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '委托ID',
  `user_id` BIGINT NOT NULL COMMENT '被委托人ID（原审批人）',
  `user_name` VARCHAR(50) COMMENT '被委托人姓名',
  `delegate_user_id` BIGINT NOT NULL COMMENT '委托人ID（代理人）',
  `delegate_user_name` VARCHAR(50) COMMENT '委托人姓名',
  `start_time` DATETIME COMMENT '开始时间',
  `end_time` DATETIME COMMENT '结束时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_user_delegate` (`user_id`, `delegate_user_id`),
  KEY `idx_delegate_user` (`delegate_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批委托表';

-- =============================================
-- 三、修改申请表结构
-- =============================================

-- 请假申请表增加字段
ALTER TABLE `oa_leave_apply`
  ADD COLUMN `flow_id` BIGINT COMMENT '流程ID' AFTER `applicant_id`,
  ADD COLUMN `form_data` TEXT COMMENT '表单数据JSON' AFTER `attachment`;

-- 加班申请表增加字段
ALTER TABLE `oa_overtime_apply`
  ADD COLUMN `flow_id` BIGINT COMMENT '流程ID' AFTER `applicant_id`,
  ADD COLUMN `form_data` TEXT COMMENT '表单数据JSON' AFTER `reason`;

-- 出差申请表增加字段
ALTER TABLE `oa_travel_apply`
  ADD COLUMN `flow_id` BIGINT COMMENT '流程ID' AFTER `applicant_id`,
  ADD COLUMN `form_data` TEXT COMMENT '表单数据JSON' AFTER `companions`;

-- 报销申请表增加字段
ALTER TABLE `oa_expense_apply`
  ADD COLUMN `flow_id` BIGINT COMMENT '流程ID' AFTER `applicant_id`,
  ADD COLUMN `form_data` TEXT COMMENT '表单数据JSON' AFTER `attachments`;

-- 采购申请表增加字段
ALTER TABLE `oa_purchase_apply`
  ADD COLUMN `flow_id` BIGINT COMMENT '流程ID' AFTER `applicant_id`;

-- =============================================
-- 四、更新权限菜单
-- =============================================

-- 添加流程管理菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(90, 20, '流程管理', 'approval:flow', 1, '/approval/flow', 'approval/flow/index', 'el-icon-share', 10, 1, 1);

-- 为超级管理员分配新权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES (1, 90);

-- =============================================
-- 完成
-- =============================================
SELECT '审批流程升级完成！' AS message;
