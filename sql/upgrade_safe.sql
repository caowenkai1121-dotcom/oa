-- =============================================
-- OA系统升级SQL脚本 (安全版本)
-- 添加缺失的表结构
-- =============================================

USE `oa_system`;

-- =============================================
-- 一、审批任务表（缺失）
-- =============================================

CREATE TABLE IF NOT EXISTS `oa_approval_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `record_id` bigint(20) NOT NULL COMMENT '审批记录ID',
  `node_id` bigint(20) DEFAULT NULL COMMENT '节点ID',
  `node_name` varchar(50) DEFAULT NULL COMMENT '节点名称',
  `user_id` bigint(20) NOT NULL COMMENT '审批人ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '审批人姓名',
  `task_type` tinyint(1) DEFAULT 1 COMMENT '任务类型：1审批 2抄送 3加签',
  `task_status` tinyint(1) DEFAULT 0 COMMENT '任务状态：0待处理 1已处理 2已转交 3已取消',
  `action` tinyint(1) DEFAULT NULL COMMENT '操作：1同意 2拒绝 3退回 4转交 5加签',
  `opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `attachment` varchar(500) DEFAULT NULL COMMENT '附件',
  `delegate_from_id` bigint(20) DEFAULT NULL COMMENT '转交来源用户ID',
  `delegate_from_name` varchar(50) DEFAULT NULL COMMENT '转交来源用户姓名',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序（依次审批时使用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_record_id` (`record_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_node_id` (`node_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批任务表';

-- =============================================
-- 二、会议室表
-- =============================================

CREATE TABLE IF NOT EXISTS `oa_meeting_room` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会议室ID',
  `room_name` varchar(100) NOT NULL COMMENT '会议室名称',
  `room_code` varchar(50) DEFAULT NULL COMMENT '会议室编码',
  `location` varchar(200) DEFAULT NULL COMMENT '位置',
  `capacity` int(11) DEFAULT 10 COMMENT '容纳人数',
  `facilities` varchar(500) DEFAULT NULL COMMENT '设施设备',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0停用 1可用',
  `manager_id` bigint(20) DEFAULT NULL COMMENT '管理员ID',
  `manager_name` varchar(50) DEFAULT NULL COMMENT '管理员姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室表';

-- =============================================
-- 三、会议室预约表
-- =============================================

CREATE TABLE IF NOT EXISTS `oa_meeting_room_booking` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `room_id` bigint(20) NOT NULL COMMENT '会议室ID',
  `room_name` varchar(100) DEFAULT NULL COMMENT '会议室名称',
  `meeting_id` bigint(20) DEFAULT NULL COMMENT '关联会议ID',
  `user_id` bigint(20) NOT NULL COMMENT '预约人ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '预约人姓名',
  `title` varchar(200) NOT NULL COMMENT '会议主题',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待审核 1已通过 2已拒绝 3已取消',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室预约表';

-- =============================================
-- 四、员工合同表
-- =============================================

CREATE TABLE IF NOT EXISTS `oa_employee_contract` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '合同ID',
  `user_id` bigint(20) NOT NULL COMMENT '员工ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '员工姓名',
  `contract_no` varchar(50) DEFAULT NULL COMMENT '合同编号',
  `contract_type` tinyint(1) DEFAULT 1 COMMENT '合同类型：1固定期限 2无固定期限 3完成一定任务',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `sign_date` date DEFAULT NULL COMMENT '签订日期',
  `probation_months` int(11) DEFAULT 0 COMMENT '试用期(月)',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1有效 2到期 3终止',
  `file_path` varchar(500) DEFAULT NULL COMMENT '合同文件路径',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工合同表';

-- =============================================
-- 五、文件夹表
-- =============================================

CREATE TABLE IF NOT EXISTS `oa_folder` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件夹ID',
  `folder_name` varchar(100) NOT NULL COMMENT '文件夹名称',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父文件夹ID',
  `owner_id` bigint(20) NOT NULL COMMENT '所有者ID',
  `is_public` tinyint(1) DEFAULT 0 COMMENT '是否公开',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件夹表';

-- =============================================
-- 六、文件版本表
-- =============================================

CREATE TABLE IF NOT EXISTS `oa_file_version` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '版本ID',
  `file_id` bigint(20) NOT NULL COMMENT '文件ID',
  `version` int(11) NOT NULL COMMENT '版本号',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小',
  `operator_id` bigint(20) NOT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_file_id` (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件版本表';

-- =============================================
-- 七、文件分享表
-- =============================================

CREATE TABLE IF NOT EXISTS `oa_file_share` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分享ID',
  `file_id` bigint(20) NOT NULL COMMENT '文件ID',
  `file_name` varchar(200) DEFAULT NULL COMMENT '文件名称',
  `share_user_id` bigint(20) NOT NULL COMMENT '分享人ID',
  `share_user_name` varchar(50) DEFAULT NULL COMMENT '分享人姓名',
  `target_user_id` bigint(20) NOT NULL COMMENT '目标用户ID',
  `target_user_name` varchar(50) DEFAULT NULL COMMENT '目标用户姓名',
  `permission` tinyint(1) DEFAULT 1 COMMENT '权限：1查看 2编辑',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_share_user_id` (`share_user_id`),
  KEY `idx_target_user_id` (`target_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件分享表';

-- =============================================
-- 八、安全添加字段 - 使用存储过程
-- =============================================

DELIMITER //

-- 创建安全添加字段的存储过程
DROP PROCEDURE IF EXISTS safe_add_column//
CREATE PROCEDURE safe_add_column(
    IN table_name_param VARCHAR(100),
    IN column_name_param VARCHAR(100),
    IN column_definition VARCHAR(500)
)
BEGIN
    DECLARE column_exists INT DEFAULT 0;

    SELECT COUNT(*) INTO column_exists
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = table_name_param
    AND COLUMN_NAME = column_name_param;

    IF column_exists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', table_name_param, '` ADD COLUMN `', column_name_param, '` ', column_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//

DELIMITER ;

-- 员工表字段
CALL safe_add_column('sys_employee', 'position_name', "varchar(50) DEFAULT NULL COMMENT '岗位名称' AFTER `position_id`");
CALL safe_add_column('sys_employee', 'dept_name', "varchar(100) DEFAULT NULL COMMENT '部门名称' AFTER `dept_id`");

-- 审批记录表字段
CALL safe_add_column('oa_approval_record', 'flow_id', "bigint(20) DEFAULT NULL COMMENT '流程ID' AFTER `business_id`");
CALL safe_add_column('oa_approval_record', 'flow_name', "varchar(100) DEFAULT NULL COMMENT '流程名称' AFTER `flow_id`");
CALL safe_add_column('oa_approval_record', 'current_node_ids', "varchar(500) DEFAULT NULL COMMENT '当前节点ID列表(JSON)' AFTER `current_node`");
CALL safe_add_column('oa_approval_record', 'form_data', "text COMMENT '表单数据JSON' AFTER `current_node_ids`");
CALL safe_add_column('oa_approval_record', 'submit_time', "datetime DEFAULT NULL COMMENT '提交时间' AFTER `form_data`");

-- 审批节点表字段
CALL safe_add_column('oa_approval_node', 'node_mode', "tinyint(1) DEFAULT 1 COMMENT '节点模式：1单人审批 2会签 3或签 4依次审批 5抄送' AFTER `node_type`");
CALL safe_add_column('oa_approval_node', 'approver_type', "tinyint(1) DEFAULT 1 COMMENT '审批人类型：1指定人员 2部门负责人 3角色' AFTER `node_mode`");
CALL safe_add_column('oa_approval_node', 'approver_ids', "varchar(500) DEFAULT NULL COMMENT '审批人ID列表(JSON)' AFTER `approver_type`");

-- 审批日志表字段
CALL safe_add_column('oa_approval_log', 'attachment', "varchar(500) DEFAULT NULL COMMENT '附件' AFTER `opinion`");
CALL safe_add_column('oa_approval_log', 'to_node_id', "bigint(20) DEFAULT NULL COMMENT '目标节点ID（退回时使用）' AFTER `attachment`");
CALL safe_add_column('oa_approval_log', 'delegate_from_id', "bigint(20) DEFAULT NULL COMMENT '转交来源用户ID' AFTER `to_node_id`");
CALL safe_add_column('oa_approval_log', 'delegate_to_id', "bigint(20) DEFAULT NULL COMMENT '转交目标用户ID' AFTER `delegate_from_id`");
CALL safe_add_column('oa_approval_log', 'delegate_to_name', "varchar(50) DEFAULT NULL COMMENT '转交目标用户姓名' AFTER `delegate_to_id`");
CALL safe_add_column('oa_approval_log', 'extra_data', "text COMMENT '额外数据JSON' AFTER `delegate_to_name`");

-- 会议表字段（腾讯会议集成）
CALL safe_add_column('oa_meeting', 'is_online', "tinyint(1) DEFAULT 0 COMMENT '是否线上会议：0线下 1线上' AFTER `status`");
CALL safe_add_column('oa_meeting', 'platform', "varchar(50) DEFAULT NULL COMMENT '会议平台：tencent/dingtalk/zoom/feishu' AFTER `is_online`");
CALL safe_add_column('oa_meeting', 'meeting_id', "varchar(100) DEFAULT NULL COMMENT '会议ID（第三方平台）' AFTER `platform`");
CALL safe_add_column('oa_meeting', 'meeting_code', "varchar(50) DEFAULT NULL COMMENT '会议号' AFTER `meeting_id`");
CALL safe_add_column('oa_meeting', 'meeting_link', "varchar(500) DEFAULT NULL COMMENT '会议链接' AFTER `meeting_code`");
CALL safe_add_column('oa_meeting', 'meeting_password', "varchar(50) DEFAULT NULL COMMENT '会议密码' AFTER `meeting_link`");
CALL safe_add_column('oa_meeting', 'external_attendees', "varchar(1000) DEFAULT NULL COMMENT '外部参会人（邮箱列表）' AFTER `meeting_password`");

-- 删除存储过程
DROP PROCEDURE IF EXISTS safe_add_column;

-- =============================================
-- 九、初始化会议室数据
-- =============================================

INSERT IGNORE INTO `oa_meeting_room` (`id`, `room_name`, `room_code`, `location`, `capacity`, `facilities`, `status`, `remark`) VALUES
(1, '第一会议室', 'MR001', 'A栋3楼', 20, '投影仪,白板,视频会议系统', 1, '大型会议室'),
(2, '第二会议室', 'MR002', 'A栋3楼', 10, '投影仪,白板', 1, '中型会议室'),
(3, '第三会议室', 'MR003', 'B栋2楼', 8, '电视,白板', 1, '小型会议室'),
(4, '培训室', 'TR001', 'A栋5楼', 50, '投影仪,音响,麦克风', 1, '培训专用'),
(5, '视频会议室', 'VR001', 'B栋3楼', 15, '视频会议系统,投影仪', 1, '远程会议专用');

-- =============================================
-- 完成
-- =============================================
SELECT '数据库升级完成！' AS message;
