-- =============================================
-- 人事调转离模块数据库脚本
-- 创建时间：2026-04-03
-- 包含：入职申请、转正申请、调动申请、离职申请、工作交接清单
-- =============================================

USE `oa_system`;

-- =============================================
-- 一、入职申请表
-- =============================================
DROP TABLE IF EXISTS `oa_hr_entry_apply`;
CREATE TABLE `oa_hr_entry_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '入职申请ID',
  `applicant_id` bigint(20) DEFAULT NULL COMMENT '申请人ID（人事发起时有值）',
  `applicant_name` varchar(50) NOT NULL COMMENT '申请人姓名',
  `gender` tinyint(1) DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  `birth_date` date DEFAULT NULL COMMENT '出生日期',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `dept_id` bigint(20) NOT NULL COMMENT '入职部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '入职部门名称',
  `position_id` bigint(20) NOT NULL COMMENT '入职岗位ID',
  `position_name` varchar(100) DEFAULT NULL COMMENT '入职岗位名称',
  `entry_date` date NOT NULL COMMENT '入职日期',
  `probation_months` int(11) DEFAULT 3 COMMENT '试用期(月)',
  `salary` decimal(12,2) DEFAULT NULL COMMENT '薪资',
  `education` varchar(50) DEFAULT NULL COMMENT '学历',
  `school` varchar(100) DEFAULT NULL COMMENT '毕业院校',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `work_years` int(11) DEFAULT 0 COMMENT '工作年限',
  `emergency_contact` varchar(50) DEFAULT NULL COMMENT '紧急联系人',
  `emergency_phone` varchar(20) DEFAULT NULL COMMENT '紧急联系电话',
  `address` varchar(200) DEFAULT NULL COMMENT '居住地址',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `resume_attachment` varchar(500) DEFAULT NULL COMMENT '简历附件',
  `other_attachment` varchar(500) DEFAULT NULL COMMENT '其他附件',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `flow_id` bigint(20) DEFAULT NULL COMMENT '审批流程ID',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回',
  `created_user_id` bigint(20) DEFAULT NULL COMMENT '入职后创建的用户ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入职申请表';

-- =============================================
-- 二、转正申请表
-- =============================================
DROP TABLE IF EXISTS `oa_hr_regular_apply`;
CREATE TABLE `oa_hr_regular_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '转正申请ID',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `dept_id` bigint(20) NOT NULL COMMENT '部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `position_id` bigint(20) DEFAULT NULL COMMENT '岗位ID',
  `position_name` varchar(100) DEFAULT NULL COMMENT '岗位名称',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `probation_start_date` date DEFAULT NULL COMMENT '试用期开始日期',
  `probation_end_date` date DEFAULT NULL COMMENT '试用期结束日期',
  `probation_months` int(11) DEFAULT 3 COMMENT '试用期(月)',
  `regular_date` date DEFAULT NULL COMMENT '申请转正日期',
  `work_summary` text COMMENT '试用期工作总结',
  `achievements` text COMMENT '工作成果',
  `self_evaluation` text COMMENT '自我评价',
  `improvements` text COMMENT '改进方向',
  `attachment` varchar(500) DEFAULT NULL COMMENT '附件',
  `flow_id` bigint(20) DEFAULT NULL COMMENT '审批流程ID',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回',
  `leader_id` bigint(20) DEFAULT NULL COMMENT '直属领导ID',
  `leader_name` varchar(50) DEFAULT NULL COMMENT '直属领导姓名',
  `leader_evaluation` text COMMENT '领导评价',
  `leader_score` int(11) DEFAULT NULL COMMENT '领导评分(1-100)',
  `leader_opinion` varchar(500) DEFAULT NULL COMMENT '领导意见',
  `leader_time` datetime DEFAULT NULL COMMENT '领导评价时间',
  `hr_id` bigint(20) DEFAULT NULL COMMENT '人事确认人ID',
  `hr_name` varchar(50) DEFAULT NULL COMMENT '人事确认人姓名',
  `hr_opinion` varchar(500) DEFAULT NULL COMMENT '人事意见',
  `hr_time` datetime DEFAULT NULL COMMENT '人事确认时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='转正申请表';

-- =============================================
-- 三、调动申请表
-- =============================================
DROP TABLE IF EXISTS `oa_hr_transfer_apply`;
CREATE TABLE `oa_hr_transfer_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '调动申请ID',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `transfer_type` tinyint(1) NOT NULL COMMENT '调动类型：1部门调动 2岗位调动 3部门+岗位调动 4晋升 5降职',
  `original_dept_id` bigint(20) NOT NULL COMMENT '原部门ID',
  `original_dept_name` varchar(100) DEFAULT NULL COMMENT '原部门名称',
  `original_position_id` bigint(20) DEFAULT NULL COMMENT '原岗位ID',
  `original_position_name` varchar(100) DEFAULT NULL COMMENT '原岗位名称',
  `original_salary` decimal(12,2) DEFAULT NULL COMMENT '原薪资',
  `target_dept_id` bigint(20) NOT NULL COMMENT '目标部门ID',
  `target_dept_name` varchar(100) DEFAULT NULL COMMENT '目标部门名称',
  `target_position_id` bigint(20) DEFAULT NULL COMMENT '目标岗位ID',
  `target_position_name` varchar(100) DEFAULT NULL COMMENT '目标岗位名称',
  `target_salary` decimal(12,2) DEFAULT NULL COMMENT '目标薪资',
  `effective_date` date NOT NULL COMMENT '生效日期',
  `transfer_reason` varchar(500) NOT NULL COMMENT '调动原因',
  `work_handover` text COMMENT '工作交接说明',
  `attachment` varchar(500) DEFAULT NULL COMMENT '附件',
  `flow_id` bigint(20) DEFAULT NULL COMMENT '审批流程ID',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回',
  `original_dept_leader_id` bigint(20) DEFAULT NULL COMMENT '原部门负责人ID',
  `original_dept_leader_name` varchar(50) DEFAULT NULL COMMENT '原部门负责人姓名',
  `original_dept_opinion` varchar(500) DEFAULT NULL COMMENT '原部门意见',
  `original_dept_time` datetime DEFAULT NULL COMMENT '原部门审批时间',
  `target_dept_leader_id` bigint(20) DEFAULT NULL COMMENT '目标部门负责人ID',
  `target_dept_leader_name` varchar(50) DEFAULT NULL COMMENT '目标部门负责人姓名',
  `target_dept_opinion` varchar(500) DEFAULT NULL COMMENT '目标部门意见',
  `target_dept_time` datetime DEFAULT NULL COMMENT '目标部门审批时间',
  `hr_id` bigint(20) DEFAULT NULL COMMENT '人事确认人ID',
  `hr_name` varchar(50) DEFAULT NULL COMMENT '人事确认人姓名',
  `hr_opinion` varchar(500) DEFAULT NULL COMMENT '人事意见',
  `hr_time` datetime DEFAULT NULL COMMENT '人事确认时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`),
  KEY `idx_original_dept_id` (`original_dept_id`),
  KEY `idx_target_dept_id` (`target_dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调动申请表';

-- =============================================
-- 四、离职申请表
-- =============================================
DROP TABLE IF EXISTS `oa_hr_resign_apply`;
CREATE TABLE `oa_hr_resign_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '离职申请ID',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `dept_id` bigint(20) NOT NULL COMMENT '部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '部门名称',
  `position_id` bigint(20) DEFAULT NULL COMMENT '岗位ID',
  `position_name` varchar(100) DEFAULT NULL COMMENT '岗位名称',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `resign_type` tinyint(1) NOT NULL COMMENT '离职类型：1主动离职 2被动离职 3合同到期 4试用期不通过',
  `resign_reason` varchar(500) NOT NULL COMMENT '离职原因',
  `expected_leave_date` date NOT NULL COMMENT '期望离职日期',
  `actual_leave_date` date DEFAULT NULL COMMENT '实际离职日期',
  `work_handover` text COMMENT '工作交接说明',
  `attachment` varchar(500) DEFAULT NULL COMMENT '附件',
  `flow_id` bigint(20) DEFAULT NULL COMMENT '审批流程ID',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回 6已离职',
  `leader_id` bigint(20) DEFAULT NULL COMMENT '直属领导ID',
  `leader_name` varchar(50) DEFAULT NULL COMMENT '直属领导姓名',
  `leader_opinion` varchar(500) DEFAULT NULL COMMENT '直属领导意见',
  `leader_time` datetime DEFAULT NULL COMMENT '直属领导审批时间',
  `handover_status` tinyint(1) DEFAULT 0 COMMENT '交接状态：0未开始 1进行中 2已完成',
  `handover_confirm_id` bigint(20) DEFAULT NULL COMMENT '交接确认人ID',
  `handover_confirm_name` varchar(50) DEFAULT NULL COMMENT '交接确认人姓名',
  `handover_confirm_time` datetime DEFAULT NULL COMMENT '交接确认时间',
  `finance_status` tinyint(1) DEFAULT 0 COMMENT '财务确认状态：0未确认 1已确认',
  `finance_id` bigint(20) DEFAULT NULL COMMENT '财务确认人ID',
  `finance_name` varchar(50) DEFAULT NULL COMMENT '财务确认人姓名',
  `finance_opinion` varchar(500) DEFAULT NULL COMMENT '财务意见',
  `finance_time` datetime DEFAULT NULL COMMENT '财务确认时间',
  `hr_id` bigint(20) DEFAULT NULL COMMENT '人事确认人ID',
  `hr_name` varchar(50) DEFAULT NULL COMMENT '人事确认人姓名',
  `hr_opinion` varchar(500) DEFAULT NULL COMMENT '人事意见',
  `hr_time` datetime DEFAULT NULL COMMENT '人事确认时间',
  `account_disabled` tinyint(1) DEFAULT 0 COMMENT '账号是否禁用：0否 1是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_applicant_id` (`applicant_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='离职申请表';

-- =============================================
-- 五、工作交接清单表
-- =============================================
DROP TABLE IF EXISTS `oa_hr_handover_item`;
CREATE TABLE `oa_hr_handover_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '交接项ID',
  `resign_id` bigint(20) NOT NULL COMMENT '离职申请ID',
  `item_type` tinyint(1) NOT NULL COMMENT '交接类型：1工作事项 2文档资料 3资产设备 4账号权限 5钥匙门禁 6其他',
  `item_name` varchar(200) NOT NULL COMMENT '交接项名称',
  `item_content` text COMMENT '交接内容描述',
  `receiver_id` bigint(20) DEFAULT NULL COMMENT '接收人ID',
  `receiver_name` varchar(50) DEFAULT NULL COMMENT '接收人姓名',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待交接 1已交接',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `complete_time` datetime DEFAULT NULL COMMENT '交接完成时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_resign_id` (`resign_id`),
  KEY `idx_receiver_id` (`receiver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作交接清单表';

-- =============================================
-- 六、资产归还记录表
-- =============================================
DROP TABLE IF EXISTS `oa_hr_asset_return`;
CREATE TABLE `oa_hr_asset_return` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '归还记录ID',
  `resign_id` bigint(20) NOT NULL COMMENT '离职申请ID',
  `asset_id` bigint(20) NOT NULL COMMENT '资产ID',
  `asset_name` varchar(200) DEFAULT NULL COMMENT '资产名称',
  `asset_code` varchar(50) DEFAULT NULL COMMENT '资产编码',
  `receive_time` datetime DEFAULT NULL COMMENT '领用时间',
  `return_status` tinyint(1) DEFAULT 0 COMMENT '归还状态：0待归还 1已归还 2损坏赔偿 3丢失',
  `return_time` datetime DEFAULT NULL COMMENT '归还时间',
  `receiver_id` bigint(20) DEFAULT NULL COMMENT '接收人ID',
  `receiver_name` varchar(50) DEFAULT NULL COMMENT '接收人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_resign_id` (`resign_id`),
  KEY `idx_asset_id` (`asset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产归还记录表';

-- =============================================
-- 七、扩展审批类型（新增调转离类型）
-- =============================================
INSERT INTO `oa_approval_type` (`type_name`, `type_code`, `description`, `icon`, `sort`, `status`) VALUES
('入职申请', 'HR_ENTRY', '员工入职申请审批', 'UserFilled', 10, 1),
('转正申请', 'HR_REGULAR', '员工转正申请审批', 'Avatar', 11, 1),
('调动申请', 'HR_TRANSFER', '员工岗位/部门调动申请审批', 'Sort', 12, 1),
('离职申请', 'HR_RESIGN', '员工离职申请审批', 'SwitchButton', 13, 1);

-- =============================================
-- 八、新增权限菜单
-- =============================================
-- 人事调转离管理父菜单
INSERT INTO `sys_permission` (`parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
((SELECT id FROM (SELECT id FROM sys_permission WHERE permission_code = 'hr' LIMIT 1) t), '调转离管理', 'hr:transfer', 1, 'hr/transfer', NULL, 'Switch', 10, 1, 1);

-- 获取刚插入的菜单ID（用于子菜单）
SET @transfer_menu_id = LAST_INSERT_ID();

-- 子菜单
INSERT INTO `sys_permission` (`parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(@transfer_menu_id, '入职管理', 'hr:entry', 1, 'hr/transfer/entry', 'views/hr/transfer/entry/index', 'UserFilled', 1, 1, 1),
(@transfer_menu_id, '转正管理', 'hr:regular', 1, 'hr/transfer/regular', 'views/hr/transfer/regular/index', 'Avatar', 2, 1, 1),
(@transfer_menu_id, '调动管理', 'hr:transfer', 1, 'hr/transfer/move', 'views/hr/transfer/move/index', 'Sort', 3, 1, 1),
(@transfer_menu_id, '离职管理', 'hr:resign', 1, 'hr/transfer/resign', 'views/hr/transfer/resign/index', 'SwitchButton', 4, 1, 1);

-- 获取按钮权限
SET @entry_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'hr:entry' LIMIT 1);
SET @regular_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'hr:regular' LIMIT 1);
SET @transfer_perm_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'hr:transfer' AND permission_type = 1 AND path = 'hr/transfer/move' LIMIT 1);
SET @resign_menu_id = (SELECT id FROM sys_permission WHERE permission_code = 'hr:resign' LIMIT 1);

-- 按钮权限
INSERT INTO `sys_permission` (`parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
-- 入职管理按钮
(@entry_menu_id, '入职申请', 'hr:entry:apply', 2, NULL, NULL, NULL, 1, 1, 1),
(@entry_menu_id, '入职审批', 'hr:entry:approve', 2, NULL, NULL, NULL, 2, 1, 1),
(@entry_menu_id, '入职导出', 'hr:entry:export', 2, NULL, NULL, NULL, 3, 1, 1),
-- 转正管理按钮
(@regular_menu_id, '转正申请', 'hr:regular:apply', 2, NULL, NULL, NULL, 1, 1, 1),
(@regular_menu_id, '转正审批', 'hr:regular:approve', 2, NULL, NULL, NULL, 2, 1, 1),
(@regular_menu_id, '转正导出', 'hr:regular:export', 2, NULL, NULL, NULL, 3, 1, 1),
-- 调动管理按钮
(@transfer_perm_menu_id, '调动申请', 'hr:transfer:apply', 2, NULL, NULL, NULL, 1, 1, 1),
(@transfer_perm_menu_id, '调动审批', 'hr:transfer:approve', 2, NULL, NULL, NULL, 2, 1, 1),
(@transfer_perm_menu_id, '调动导出', 'hr:transfer:export', 2, NULL, NULL, NULL, 3, 1, 1),
-- 离职管理按钮
(@resign_menu_id, '离职申请', 'hr:resign:apply', 2, NULL, NULL, NULL, 1, 1, 1),
(@resign_menu_id, '离职审批', 'hr:resign:approve', 2, NULL, NULL, NULL, 2, 1, 1),
(@resign_menu_id, '离职导出', 'hr:resign:export', 2, NULL, NULL, NULL, 3, 1, 1);

-- =============================================
-- 九、为管理员角色分配调转离权限
-- =============================================
-- 获取管理员角色ID
SET @admin_role_id = (SELECT id FROM sys_role WHERE role_code = 'admin' LIMIT 1);

-- 分配权限（如果存在管理员角色）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT @admin_role_id, id FROM sys_permission
WHERE permission_code LIKE 'hr:entry%'
   OR permission_code LIKE 'hr:regular%'
   OR permission_code LIKE 'hr:transfer%'
   OR permission_code LIKE 'hr:resign%'
ON DUPLICATE KEY UPDATE role_id = role_id;

-- =============================================
-- 完成提示
-- =============================================
SELECT '人事调转离模块数据库脚本执行完成' AS message;
