-- =============================================
-- 企业OA系统数据库初始化脚本
-- 创建时间：2024
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `oa_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `oa_system`;

-- =============================================
-- 一、系统用户权限相关表
-- =============================================

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `gender` tinyint(1) DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '岗位ID',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `leave_date` date DEFAULT NULL COMMENT '离职日期',
  `user_type` tinyint(1) DEFAULT 1 COMMENT '用户类型：1普通员工 2部门负责人 3管理员',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父权限ID',
  `permission_name` varchar(50) NOT NULL COMMENT '权限名称',
  `permission_code` varchar(100) NOT NULL COMMENT '权限编码',
  `permission_type` tinyint(1) DEFAULT 1 COMMENT '类型：1菜单 2按钮',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `visible` tinyint(1) DEFAULT 1 COMMENT '是否可见',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户角色关联表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `permission_id` bigint(20) NOT NULL COMMENT '权限ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 登录日志表
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `address` varchar(200) DEFAULT NULL COMMENT '登录地点',
  `browser` varchar(100) DEFAULT NULL COMMENT '浏览器',
  `os` varchar(100) DEFAULT NULL COMMENT '操作系统',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0失败 1成功',
  `message` varchar(500) DEFAULT NULL COMMENT '消息',
  `login_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 操作日志表
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `module` varchar(100) DEFAULT NULL COMMENT '模块名称',
  `operation` varchar(100) DEFAULT NULL COMMENT '操作内容',
  `method` varchar(200) DEFAULT NULL COMMENT '方法名称',
  `params` text COMMENT '请求参数',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0失败 1成功',
  `error_msg` text COMMENT '错误消息',
  `duration` bigint(20) DEFAULT 0 COMMENT '执行时长(毫秒)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 系统配置表
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` varchar(500) DEFAULT NULL COMMENT '配置值',
  `config_name` varchar(100) NOT NULL COMMENT '配置名称',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- =============================================
-- 二、组织架构相关表
-- =============================================

-- 部门表
DROP TABLE IF EXISTS `sys_department`;
CREATE TABLE `sys_department` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '部门ID',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父部门ID',
  `dept_name` varchar(50) NOT NULL COMMENT '部门名称',
  `dept_code` varchar(50) DEFAULT NULL COMMENT '部门编码',
  `leader_id` bigint(20) DEFAULT NULL COMMENT '负责人ID',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 岗位表
DROP TABLE IF EXISTS `sys_position`;
CREATE TABLE `sys_position` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '岗位ID',
  `position_name` varchar(50) NOT NULL COMMENT '岗位名称',
  `position_code` varchar(50) NOT NULL COMMENT '岗位编码',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '所属部门ID',
  `description` varchar(500) DEFAULT NULL COMMENT '岗位描述',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

-- 员工详细信息表
DROP TABLE IF EXISTS `sys_employee`;
CREATE TABLE `sys_employee` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `employee_no` varchar(50) NOT NULL COMMENT '工号',
  `real_name` varchar(50) NOT NULL COMMENT '姓名',
  `gender` tinyint(1) DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  `birth_date` date DEFAULT NULL COMMENT '出生日期',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `position_id` bigint(20) DEFAULT NULL COMMENT '岗位ID',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `leave_date` date DEFAULT NULL COMMENT '离职日期',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1在职 2离职 3休假',
  `address` varchar(200) DEFAULT NULL COMMENT '地址',
  `emergency_contact` varchar(50) DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` varchar(20) DEFAULT NULL COMMENT '紧急联系电话',
  `education` varchar(50) DEFAULT NULL COMMENT '学历',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `school` varchar(100) DEFAULT NULL COMMENT '毕业院校',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_employee_no` (`employee_no`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- =============================================
-- 三、流程审批相关表
-- =============================================

-- 审批类型表
DROP TABLE IF EXISTS `oa_approval_type`;
CREATE TABLE `oa_approval_type` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type_name` varchar(50) NOT NULL COMMENT '类型名称',
  `type_code` varchar(50) NOT NULL COMMENT '类型编码',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批类型表';

-- 审批流程表
DROP TABLE IF EXISTS `oa_approval_flow`;
CREATE TABLE `oa_approval_flow` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `flow_name` varchar(100) NOT NULL COMMENT '流程名称',
  `type_id` bigint(20) NOT NULL COMMENT '审批类型ID',
  `description` varchar(200) DEFAULT NULL COMMENT '描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_type_id` (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程表';

-- 审批节点表
DROP TABLE IF EXISTS `oa_approval_node`;
CREATE TABLE `oa_approval_node` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `flow_id` bigint(20) NOT NULL COMMENT '流程ID',
  `node_name` varchar(50) NOT NULL COMMENT '节点名称',
  `node_type` tinyint(1) DEFAULT 1 COMMENT '节点类型：1审批 2抄送',
  `approver_type` tinyint(1) DEFAULT 1 COMMENT '审批人类型：1指定人员 2部门负责人 3角色',
  `approver_ids` varchar(500) DEFAULT NULL COMMENT '审批人ID列表',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `timeout_hours` int(11) DEFAULT 0 COMMENT '超时时间(小时)，0表示不超时',
  `auto_pass` tinyint(1) DEFAULT 0 COMMENT '是否自动通过：0否 1是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_flow_id` (`flow_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批节点表';

-- 审批记录表（通用审批单据）
DROP TABLE IF EXISTS `oa_approval_record`;
CREATE TABLE `oa_approval_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `business_type` varchar(50) NOT NULL COMMENT '业务类型：LEAVE/OVERTIME/TRAVEL/EXPENSE/PURCHASE',
  `business_id` bigint(20) NOT NULL COMMENT '业务ID',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '申请部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '申请部门名称',
  `title` varchar(200) DEFAULT NULL COMMENT '申请标题',
  `content` text COMMENT '申请内容',
  `urgent_level` tinyint(1) DEFAULT 1 COMMENT '紧急程度：1普通 2紧急 3非常紧急',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待审批 1审批中 2已通过 3已拒绝 4已撤回',
  `current_node` int(11) DEFAULT 1 COMMENT '当前审批节点',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`),
  KEY `idx_business` (`business_type`, `business_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- 审批流转日志表
DROP TABLE IF EXISTS `oa_approval_log`;
CREATE TABLE `oa_approval_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `record_id` bigint(20) NOT NULL COMMENT '审批记录ID',
  `node_id` bigint(20) DEFAULT NULL COMMENT '审批节点ID',
  `node_name` varchar(50) DEFAULT NULL COMMENT '节点名称',
  `operator_id` bigint(20) NOT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `action` tinyint(1) NOT NULL COMMENT '操作：1同意 2拒绝 3退回 4转交',
  `opinion` varchar(500) DEFAULT NULL COMMENT '审批意见',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_record_id` (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流转日志表';

-- 请假申请表
DROP TABLE IF EXISTS `oa_leave_apply`;
CREATE TABLE `oa_leave_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `leave_type` tinyint(1) NOT NULL COMMENT '请假类型：1事假 2病假 3年假 4婚假 5产假 6陪产假 7丧假 8其他',
  `start_date` datetime NOT NULL COMMENT '开始时间',
  `end_date` datetime NOT NULL COMMENT '结束时间',
  `duration` decimal(10,1) NOT NULL COMMENT '请假时长(天)',
  `reason` varchar(500) NOT NULL COMMENT '请假原因',
  `attachment` varchar(500) DEFAULT NULL COMMENT '附件',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待审批 1审批中 2已通过 3已拒绝 4已撤回',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- 加班申请表
DROP TABLE IF EXISTS `oa_overtime_apply`;
CREATE TABLE `oa_overtime_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `overtime_type` tinyint(1) NOT NULL COMMENT '加班类型：1工作日加班 2周末加班 3节假日加班',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `duration` decimal(10,1) NOT NULL COMMENT '加班时长(小时)',
  `reason` varchar(500) NOT NULL COMMENT '加班原因',
  `compensate_type` tinyint(1) DEFAULT 1 COMMENT '补偿方式：1调休 2加班费',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='加班申请表';

-- 出差申请表
DROP TABLE IF EXISTS `oa_travel_apply`;
CREATE TABLE `oa_travel_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `destination` varchar(200) NOT NULL COMMENT '出差目的地',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `duration` int(11) NOT NULL COMMENT '出差天数',
  `reason` varchar(500) NOT NULL COMMENT '出差事由',
  `companions` varchar(500) DEFAULT NULL COMMENT '随行人员ID',
  `budget` decimal(12,2) DEFAULT 0 COMMENT '费用预算',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出差申请表';

-- 报销申请表
DROP TABLE IF EXISTS `oa_expense_apply`;
CREATE TABLE `oa_expense_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `expense_type` tinyint(1) NOT NULL COMMENT '报销类型：1差旅费 2交通费 3餐饮费 4办公费 5其他',
  `amount` decimal(12,2) NOT NULL COMMENT '报销金额',
  `reason` varchar(500) NOT NULL COMMENT '报销事由',
  `attachments` varchar(1000) DEFAULT NULL COMMENT '附件列表',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销申请表';

-- 采购申请表
DROP TABLE IF EXISTS `oa_purchase_apply`;
CREATE TABLE `oa_purchase_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `purchase_type` tinyint(1) DEFAULT 1 COMMENT '采购类型：1办公用品 2设备 3其他',
  `items` text COMMENT '采购物品JSON',
  `total_amount` decimal(12,2) DEFAULT 0 COMMENT '总金额',
  `reason` varchar(500) NOT NULL COMMENT '采购原因',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购申请表';

-- =============================================
-- 四、公文管理相关表
-- =============================================

-- 公文表
DROP TABLE IF EXISTS `oa_document`;
CREATE TABLE `oa_document` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `doc_no` varchar(50) DEFAULT NULL COMMENT '公文编号',
  `title` varchar(200) NOT NULL COMMENT '公文标题',
  `doc_type` tinyint(1) NOT NULL COMMENT '公文类型：1通知 2公告 3请示 4报告 5批复 6函',
  `urgent_level` tinyint(1) DEFAULT 1 COMMENT '紧急程度：1普通 2紧急 3特急',
  `content` longtext COMMENT '公文内容',
  `attachments` varchar(1000) DEFAULT NULL COMMENT '附件列表',
  `author_id` bigint(20) NOT NULL COMMENT '拟稿人ID',
  `author_name` varchar(50) DEFAULT NULL COMMENT '拟稿人姓名',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '发文部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '发文部门名称',
  `scope_type` tinyint(1) DEFAULT 1 COMMENT '发布范围：1全公司 2指定部门 3指定人员',
  `scope_ids` varchar(500) DEFAULT NULL COMMENT '发布范围ID列表',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0草稿 1待审核 2审核中 3已发布 4已归档',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_author_id` (`author_id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公文表';

-- 公文阅读记录表
DROP TABLE IF EXISTS `oa_document_read`;
CREATE TABLE `oa_document_read` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `doc_id` bigint(20) NOT NULL COMMENT '公文ID',
  `user_id` bigint(20) NOT NULL COMMENT '阅读人ID',
  `read_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_doc_user` (`doc_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公文阅读记录表';

-- =============================================
-- 五、协同办公相关表
-- =============================================

-- 日程表
DROP TABLE IF EXISTS `oa_schedule`;
CREATE TABLE `oa_schedule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `title` varchar(200) NOT NULL COMMENT '日程标题',
  `content` varchar(500) DEFAULT NULL COMMENT '日程内容',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `all_day` tinyint(1) DEFAULT 0 COMMENT '是否全天',
  `reminder` tinyint(1) DEFAULT 0 COMMENT '提醒：0不提醒 1提前5分钟 2提前15分钟 3提前30分钟 4提前1小时',
  `location` varchar(200) DEFAULT NULL COMMENT '地点',
  `color` varchar(20) DEFAULT NULL COMMENT '颜色标记',
  `is_public` tinyint(1) DEFAULT 0 COMMENT '是否公开',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日程表';

-- 任务表
DROP TABLE IF EXISTS `oa_task`;
CREATE TABLE `oa_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '任务标题',
  `content` text COMMENT '任务内容',
  `creator_id` bigint(20) NOT NULL COMMENT '创建人ID',
  `assignee_id` bigint(20) NOT NULL COMMENT '负责人ID',
  `participant_ids` varchar(500) DEFAULT NULL COMMENT '参与人ID列表',
  `priority` tinyint(1) DEFAULT 1 COMMENT '优先级：1低 2中 3高 4紧急',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待开始 1进行中 2已完成 3已取消',
  `progress` int(11) DEFAULT 0 COMMENT '进度(%)',
  `start_date` date DEFAULT NULL COMMENT '开始日期',
  `due_date` date DEFAULT NULL COMMENT '截止日期',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `attachments` varchar(1000) DEFAULT NULL COMMENT '附件列表',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_creator_id` (`creator_id`),
  KEY `idx_assignee_id` (`assignee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- 会议表
DROP TABLE IF EXISTS `oa_meeting`;
CREATE TABLE `oa_meeting` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '会议主题',
  `content` text COMMENT '会议内容/议程',
  `organizer_id` bigint(20) NOT NULL COMMENT '组织者ID',
  `organizer_name` varchar(50) DEFAULT NULL COMMENT '组织者姓名',
  `location` varchar(200) DEFAULT NULL COMMENT '会议地点',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `attachments` varchar(1000) DEFAULT NULL COMMENT '附件列表',
  `minutes` text COMMENT '会议纪要',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待开始 1进行中 2已结束 3已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_organizer_id` (`organizer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议表';

-- 会议参会人表
DROP TABLE IF EXISTS `oa_meeting_attendee`;
CREATE TABLE `oa_meeting_attendee` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `meeting_id` bigint(20) NOT NULL COMMENT '会议ID',
  `user_id` bigint(20) NOT NULL COMMENT '参会人ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '参会人姓名',
  `is_required` tinyint(1) DEFAULT 1 COMMENT '是否必须参加',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待确认 1已确认参加 2已拒绝',
  `sign_time` datetime DEFAULT NULL COMMENT '签到时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meeting_user` (`meeting_id`, `user_id`),
  KEY `idx_meeting_id` (`meeting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议参会人表';

-- 文件表
DROP TABLE IF EXISTS `oa_file`;
CREATE TABLE `oa_file` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `file_name` varchar(200) NOT NULL COMMENT '文件名称',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小(字节)',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型',
  `folder_id` bigint(20) DEFAULT 0 COMMENT '所属文件夹ID',
  `owner_id` bigint(20) NOT NULL COMMENT '所有者ID',
  `is_public` tinyint(1) DEFAULT 0 COMMENT '是否公开',
  `permission` tinyint(1) DEFAULT 1 COMMENT '权限：1仅查看 2可编辑 3完全控制',
  `share_ids` varchar(500) DEFAULT NULL COMMENT '共享人ID列表',
  `version` int(11) DEFAULT 1 COMMENT '版本号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_owner_id` (`owner_id`),
  KEY `idx_folder_id` (`folder_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- 消息表
DROP TABLE IF EXISTS `oa_message`;
CREATE TABLE `oa_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sender_id` bigint(20) NOT NULL COMMENT '发送人ID',
  `sender_name` varchar(50) DEFAULT NULL COMMENT '发送人姓名',
  `receiver_id` bigint(20) NOT NULL COMMENT '接收人ID',
  `title` varchar(200) DEFAULT NULL COMMENT '消息标题',
  `content` text COMMENT '消息内容',
  `msg_type` tinyint(1) DEFAULT 1 COMMENT '消息类型：1系统消息 2审批提醒 3会议提醒 4任务提醒 5公文提醒',
  `business_type` varchar(50) DEFAULT NULL COMMENT '业务类型',
  `business_id` bigint(20) DEFAULT NULL COMMENT '业务ID',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_sender_id` (`sender_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- =============================================
-- 六、人事管理相关表
-- =============================================

-- 考勤表
DROP TABLE IF EXISTS `oa_attendance`;
CREATE TABLE `oa_attendance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '用户姓名',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `attendance_date` date NOT NULL COMMENT '考勤日期',
  `clock_in` datetime DEFAULT NULL COMMENT '上班打卡时间',
  `clock_out` datetime DEFAULT NULL COMMENT '下班打卡时间',
  `clock_in_status` tinyint(1) DEFAULT 1 COMMENT '上班状态：1正常 2迟到 3旷工',
  `clock_out_status` tinyint(1) DEFAULT 1 COMMENT '下班状态：1正常 2早退 3旷工',
  `work_hours` decimal(10,1) DEFAULT 0 COMMENT '工作时长(小时)',
  `overtime_hours` decimal(10,1) DEFAULT 0 COMMENT '加班时长(小时)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `attendance_date`),
  KEY `idx_attendance_date` (`attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤表';

-- 年假余额表
DROP TABLE IF EXISTS `oa_annual_leave`;
CREATE TABLE `oa_annual_leave` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `year` int(11) NOT NULL COMMENT '年份',
  `total_days` decimal(10,1) DEFAULT 0 COMMENT '年假总天数',
  `used_days` decimal(10,1) DEFAULT 0 COMMENT '已使用天数',
  `remain_days` decimal(10,1) DEFAULT 0 COMMENT '剩余天数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_year` (`user_id`, `year`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年假余额表';

-- 薪资表
DROP TABLE IF EXISTS `oa_salary`;
CREATE TABLE `oa_salary` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '用户姓名',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID',
  `year` int(11) NOT NULL COMMENT '年份',
  `month` int(11) NOT NULL COMMENT '月份',
  `base_salary` decimal(12,2) DEFAULT 0 COMMENT '基本工资',
  `performance_salary` decimal(12,2) DEFAULT 0 COMMENT '绩效工资',
  `overtime_pay` decimal(12,2) DEFAULT 0 COMMENT '加班费',
  `bonus` decimal(12,2) DEFAULT 0 COMMENT '奖金',
  `allowance` decimal(12,2) DEFAULT 0 COMMENT '补贴',
  `deduction` decimal(12,2) DEFAULT 0 COMMENT '扣款',
  `insurance` decimal(12,2) DEFAULT 0 COMMENT '社保',
  `housing_fund` decimal(12,2) DEFAULT 0 COMMENT '公积金',
  `tax` decimal(12,2) DEFAULT 0 COMMENT '个人所得税',
  `actual_salary` decimal(12,2) DEFAULT 0 COMMENT '实发工资',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待确认 1已确认 2已发放',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_year_month` (`user_id`, `year`, `month`),
  KEY `idx_year_month` (`year`, `month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='薪资表';

-- 培训表
DROP TABLE IF EXISTS `oa_training`;
CREATE TABLE `oa_training` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL COMMENT '培训主题',
  `content` text COMMENT '培训内容',
  `lecturer` varchar(50) DEFAULT NULL COMMENT '讲师',
  `location` varchar(200) DEFAULT NULL COMMENT '培训地点',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `organizer_id` bigint(20) NOT NULL COMMENT '组织人ID',
  `participant_ids` text COMMENT '参与人ID列表',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待开始 1进行中 2已结束 3已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训表';

-- 培训签到表
DROP TABLE IF EXISTS `oa_training_sign`;
CREATE TABLE `oa_training_sign` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `training_id` bigint(20) NOT NULL COMMENT '培训ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `sign_time` datetime DEFAULT NULL COMMENT '签到时间',
  `score` decimal(5,1) DEFAULT NULL COMMENT '评分',
  `feedback` varchar(500) DEFAULT NULL COMMENT '反馈',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_training_user` (`training_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训签到表';

-- =============================================
-- 七、财务管理相关表
-- =============================================

-- 发票表
DROP TABLE IF EXISTS `oa_invoice`;
CREATE TABLE `oa_invoice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `invoice_no` varchar(50) NOT NULL COMMENT '发票号码',
  `invoice_type` tinyint(1) NOT NULL COMMENT '发票类型：1增值税专用发票 2增值税普通发票 3电子发票',
  `invoice_title` varchar(200) NOT NULL COMMENT '发票抬头',
  `amount` decimal(12,2) NOT NULL COMMENT '金额',
  `tax_amount` decimal(12,2) DEFAULT 0 COMMENT '税额',
  `invoice_date` date NOT NULL COMMENT '开票日期',
  `seller` varchar(200) DEFAULT NULL COMMENT '销售方',
  `buyer` varchar(200) DEFAULT NULL COMMENT '购买方',
  `file_path` varchar(500) DEFAULT NULL COMMENT '发票文件路径',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待审核 1已审核 2已归档',
  `submitter_id` bigint(20) NOT NULL COMMENT '提交人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_invoice_no` (`invoice_no`),
  KEY `idx_invoice_date` (`invoice_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票表';

-- 财务台账表
DROP TABLE IF EXISTS `oa_finance_ledger`;
CREATE TABLE `oa_finance_ledger` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ledger_type` tinyint(1) NOT NULL COMMENT '类型：1收入 2支出',
  `category` varchar(50) NOT NULL COMMENT '分类',
  `amount` decimal(12,2) NOT NULL COMMENT '金额',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `transaction_date` date NOT NULL COMMENT '交易日期',
  `payment_method` varchar(50) DEFAULT NULL COMMENT '支付方式',
  `reference_no` varchar(100) DEFAULT NULL COMMENT '关联单号',
  `operator_id` bigint(20) NOT NULL COMMENT '操作人ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_transaction_date` (`transaction_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务台账表';

-- =============================================
-- 八、初始化数据
-- =============================================

-- 插入默认角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `status`, `sort`) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限', 1, 1),
(2, '管理员', 'ADMIN', '系统管理员，管理日常事务', 1, 2),
(3, '部门负责人', 'DEPT_MANAGER', '部门负责人，管理本部门事务', 1, 3),
(4, '普通员工', 'EMPLOYEE', '普通员工，基本功能权限', 1, 4);

-- 插入默认管理员账号（密码为 admin123，使用BCrypt加密）
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `email`, `phone`, `gender`, `status`, `user_type`, `remark`) VALUES
(1, 'admin', '$2a$10$VCyLzQzeOoUDuY5Z.fVE/.G8zHAOISGF221nprJFVMWx74LJaeqga', '系统管理员', 'admin@example.com', '13800138000', 1, 1, 3, '系统默认管理员账号');

-- 关联管理员角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 插入默认部门
INSERT INTO `sys_department` (`id`, `parent_id`, `dept_name`, `dept_code`, `sort`, `status`) VALUES
(1, 0, '总公司', 'HQ', 1, 1),
(2, 1, '行政部', 'XZB', 1, 1),
(3, 1, '人事部', 'RSB', 2, 1),
(4, 1, '财务部', 'CWB', 3, 1),
(5, 1, '技术部', 'JSB', 4, 1),
(6, 1, '市场部', 'SCB', 5, 1);

-- 插入默认岗位
INSERT INTO `sys_position` (`id`, `position_name`, `position_code`, `dept_id`, `sort`, `status`) VALUES
(1, '总经理', 'GM', 1, 1, 1),
(2, '部门经理', 'DM', NULL, 2, 1),
(3, '行政专员', 'AC', 2, 3, 1),
(4, '人事专员', 'HC', 3, 4, 1),
(5, '财务专员', 'FC', 4, 5, 1),
(6, '软件工程师', 'SE', 5, 6, 1),
(7, '市场专员', 'MC', 6, 7, 1);

-- 插入默认审批类型
INSERT INTO `oa_approval_type` (`id`, `type_name`, `type_code`, `description`, `icon`, `sort`, `status`) VALUES
(1, '请假审批', 'LEAVE', '员工请假申请审批', 'el-icon-date', 1, 1),
(2, '加班审批', 'OVERTIME', '员工加班申请审批', 'el-icon-time', 2, 1),
(3, '出差审批', 'TRAVEL', '员工出差申请审批', 'el-icon-location', 3, 1),
(4, '报销审批', 'EXPENSE', '费用报销申请审批', 'el-icon-money', 4, 1),
(5, '采购审批', 'PURCHASE', '物品采购申请审批', 'el-icon-shopping-cart', 5, 1);

-- 插入系统配置
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_name`, `description`) VALUES
('login_timeout', '30', '登录超时时间', '单位：分钟'),
('password_min_length', '6', '密码最小长度', '密码最小字符数'),
('attendance_start_time', '09:00', '上班时间', '标准上班时间'),
('attendance_end_time', '18:00', '下班时间', '标准下班时间'),
('annual_leave_days', '5', '年假天数', '默认年假天数');

-- 插入权限菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
-- 系统管理
(1, 0, '系统管理', 'system', 1, '/system', 'Layout', 'el-icon-setting', 1, 1, 1),
(2, 1, '用户管理', 'system:user', 1, '/system/user', 'system/user/index', 'el-icon-user', 1, 1, 1),
(3, 1, '角色管理', 'system:role', 1, '/system/role', 'system/role/index', 'el-icon-s-custom', 2, 1, 1),
(4, 1, '权限管理', 'system:permission', 1, '/system/permission', 'system/permission/index', 'el-icon-lock', 3, 1, 1),
(5, 1, '部门管理', 'system:dept', 1, '/system/dept', 'system/dept/index', 'el-icon-office-building', 4, 1, 1),
(6, 1, '岗位管理', 'system:position', 1, '/system/position', 'system/position/index', 'el-icon-suitcase', 5, 1, 1),
(7, 1, '系统配置', 'system:config', 1, '/system/config', 'system/config/index', 'el-icon-s-tools', 6, 1, 1),
(8, 1, '操作日志', 'system:log', 1, '/system/log', 'system/log/index', 'el-icon-document', 7, 1, 1),
(9, 1, '在线用户', 'system:monitor', 1, '/system/monitor/online', 'system/monitor/online', 'el-icon-user', 8, 1, 1),

-- 组织架构
(10, 0, '组织架构', 'org', 1, '/org', 'Layout', 'el-icon-s-grid', 2, 1, 1),
(11, 10, '员工管理', 'org:employee', 1, '/org/employee', 'org/employee/index', 'el-icon-s-check', 1, 1, 1),
(12, 10, '通讯录', 'org:contacts', 1, '/org/contacts', 'org/contacts/index', 'el-icon-phone', 2, 1, 1),

-- 流程审批
(20, 0, '流程审批', 'approval', 1, '/approval', 'Layout', 'el-icon-s-claim', 3, 1, 1),
(21, 20, '我的待办', 'approval:todo', 1, '/approval/todo', 'approval/todo/index', 'el-icon-edit-outline', 1, 1, 1),
(22, 20, '我的已办', 'approval:done', 1, '/approval/done', 'approval/done/index', 'el-icon-finished', 2, 1, 1),
(23, 20, '我发起的', 'approval:mine', 1, '/approval/mine', 'approval/mine/index', 'el-icon-s-promotion', 3, 1, 1),
(24, 20, '审批设置', 'approval:setting', 1, '/approval/setting', 'approval/setting/index', 'el-icon-setting', 4, 1, 1),
(25, 20, '请假申请', 'approval:leave', 1, '/approval/leave', 'approval/leave/index', 'el-icon-date', 5, 1, 1),
(26, 20, '加班申请', 'approval:overtime', 1, '/approval/overtime', 'approval/overtime/index', 'el-icon-time', 6, 1, 1),
(27, 20, '出差申请', 'approval:travel', 1, '/approval/travel', 'approval/travel/index', 'el-icon-location', 7, 1, 1),
(28, 20, '报销申请', 'approval:expense', 1, '/approval/expense', 'approval/expense/index', 'el-icon-money', 8, 1, 1),
(29, 20, '采购申请', 'approval:purchase', 1, '/approval/purchase', 'approval/purchase/index', 'el-icon-shopping-cart', 9, 1, 1),

-- 公文管理
(30, 0, '公文管理', 'document', 1, '/document', 'Layout', 'el-icon-document', 4, 1, 1),
(31, 30, '公文起草', 'document:draft', 1, '/document/draft', 'document/draft/index', 'el-icon-edit', 1, 1, 1),
(32, 30, '公文审核', 'document:audit', 1, '/document/audit', 'document/audit/index', 'el-icon-check', 2, 1, 1),
(33, 30, '公文查阅', 'document:view', 1, '/document/view', 'document/view/index', 'el-icon-reading', 3, 1, 1),
(34, 30, '公文归档', 'document:archive', 1, '/document/archive', 'document/archive/index', 'el-icon-files', 4, 1, 1),

-- 协同办公
(40, 0, '协同办公', 'office', 1, '/office', 'Layout', 'el-icon-s-cooperation', 5, 1, 1),
(41, 40, '日程管理', 'office:schedule', 1, '/office/schedule', 'office/schedule/index', 'el-icon-date', 1, 1, 1),
(42, 40, '任务管理', 'office:task', 1, '/office/task', 'office/task/index', 'el-icon-s-claim', 2, 1, 1),
(43, 40, '会议管理', 'office:meeting', 1, '/office/meeting', 'office/meeting/index', 'el-icon-chat-dot-round', 3, 1, 1),
(44, 40, '文件管理', 'office:file', 1, '/office/file', 'office/file/index', 'el-icon-folder', 4, 1, 1),
(45, 40, '消息中心', 'office:message', 1, '/office/message', 'office/message/index', 'el-icon-message', 5, 1, 1),

-- 人事管理
(50, 0, '人事管理', 'hr', 1, '/hr', 'Layout', 'el-icon-s-management', 6, 1, 1),
(51, 50, '考勤管理', 'hr:attendance', 1, '/hr/attendance', 'hr/attendance/index', 'el-icon-time', 1, 1, 1),
(52, 50, '薪资管理', 'hr:salary', 1, '/hr/salary', 'hr/salary/index', 'el-icon-money', 2, 1, 1),
(53, 50, '培训管理', 'hr:training', 1, '/hr/training', 'hr/training/index', 'el-icon-reading', 3, 1, 1),

-- 财务管理
(60, 0, '财务管理', 'finance', 1, '/finance', 'Layout', 'el-icon-money', 7, 1, 1),
(61, 60, '发票管理', 'finance:invoice', 1, '/finance/invoice', 'finance/invoice/index', 'el-icon-document', 1, 1, 1),
(62, 60, '财务台账', 'finance:ledger', 1, '/finance/ledger', 'finance/ledger/index', 'el-icon-notebook-2', 2, 1, 1),

-- 数据统计
(70, 0, '数据统计', 'statistics', 1, '/statistics', 'Layout', 'el-icon-s-data', 8, 1, 1),
(71, 70, '统计分析', 'statistics:analysis', 1, '/statistics/analysis', 'statistics/analysis/index', 'el-icon-data-analysis', 1, 1, 1),

-- 个人中心
(80, 0, '个人中心', 'profile', 1, '/profile', 'Layout', 'el-icon-user-solid', 9, 0, 1),
(81, 80, '个人信息', 'profile:info', 1, '/profile/info', 'profile/info/index', 'el-icon-user', 1, 1, 1),
(82, 80, '修改密码', 'profile:password', 1, '/profile/password', 'profile/password/index', 'el-icon-lock', 2, 1, 1);

-- 为超级管理员分配所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;

-- 为普通员工分配基本权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(4, 21), (4, 22), (4, 23), (4, 25), (4, 26), (4, 27), (4, 28), (4, 29),
(4, 31), (4, 33),
(4, 41), (4, 42), (4, 43), (4, 44), (4, 45),
(4, 51),
(4, 71),
(4, 81), (4, 82);

-- 为部门负责人分配权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(3, 21), (3, 22), (3, 23), (3, 24), (3, 25), (3, 26), (3, 27), (3, 28), (3, 29),
(3, 31), (3, 32), (3, 33),
(3, 41), (3, 42), (3, 43), (3, 44), (3, 45),
(3, 51),
(3, 71),
(3, 81), (3, 82);

-- =============================================
-- 完成
-- =============================================
SELECT '数据库初始化完成！' AS message;
