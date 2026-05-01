-- =============================================
-- OA系统V2.0升级脚本
-- 新增：员工档案、会议室、文件管理、视频会议等功能
-- =============================================

USE `oa_system`;

-- =============================================
-- 一、员工档案相关表
-- =============================================

-- 员工合同表
DROP TABLE IF EXISTS `oa_employee_contract`;
CREATE TABLE `oa_employee_contract` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '合同ID',
  `user_id` bigint(20) NOT NULL COMMENT '员工ID',
  `contract_no` varchar(50) DEFAULT NULL COMMENT '合同编号',
  `contract_type` tinyint(1) NOT NULL COMMENT '合同类型：1固定期限 2无固定期限 3以完成一定工作为期限',
  `start_date` date NOT NULL COMMENT '合同开始日期',
  `end_date` date DEFAULT NULL COMMENT '合同结束日期',
  `sign_date` date DEFAULT NULL COMMENT '签订日期',
  `probation_months` int(11) DEFAULT 0 COMMENT '试用期月数',
  `probation_end_date` date DEFAULT NULL COMMENT '试用期结束日期',
  `contract_status` tinyint(1) DEFAULT 1 COMMENT '合同状态：1生效中 2已到期 3已解除',
  `terminate_date` date DEFAULT NULL COMMENT '解除日期',
  `terminate_reason` varchar(500) DEFAULT NULL COMMENT '解除原因',
  `attachment` varchar(500) DEFAULT NULL COMMENT '合同附件',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_contract_status` (`contract_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工合同表';

-- 员工教育经历表
DROP TABLE IF EXISTS `oa_employee_education`;
CREATE TABLE `oa_employee_education` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '员工ID',
  `school` varchar(100) NOT NULL COMMENT '学校名称',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `education` varchar(20) NOT NULL COMMENT '学历：高中/大专/本科/硕士/博士',
  `degree` varchar(20) DEFAULT NULL COMMENT '学位',
  `start_date` date DEFAULT NULL COMMENT '开始日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `is_highest` tinyint(1) DEFAULT 0 COMMENT '是否最高学历',
  `certificate_no` varchar(50) DEFAULT NULL COMMENT '证书编号',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工教育经历表';

-- 员工工作经历表
DROP TABLE IF EXISTS `oa_employee_work_history`;
CREATE TABLE `oa_employee_work_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '员工ID',
  `company` varchar(100) NOT NULL COMMENT '公司名称',
  `position` varchar(50) DEFAULT NULL COMMENT '职位',
  `department` varchar(50) DEFAULT NULL COMMENT '部门',
  `start_date` date DEFAULT NULL COMMENT '开始日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `work_content` varchar(500) DEFAULT NULL COMMENT '工作内容',
  `leave_reason` varchar(200) DEFAULT NULL COMMENT '离职原因',
  `witness` varchar(50) DEFAULT NULL COMMENT '证明人',
  `witness_phone` varchar(20) DEFAULT NULL COMMENT '证明人电话',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工工作经历表';

-- 员工家庭成员表
DROP TABLE IF EXISTS `oa_employee_family`;
CREATE TABLE `oa_employee_family` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '员工ID',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `relationship` varchar(20) NOT NULL COMMENT '关系：配偶/子女/父母',
  `gender` tinyint(1) DEFAULT 0 COMMENT '性别：0未知 1男 2女',
  `birth_date` date DEFAULT NULL COMMENT '出生日期',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `work_unit` varchar(100) DEFAULT NULL COMMENT '工作单位',
  `position` varchar(50) DEFAULT NULL COMMENT '职位',
  `is_emergency` tinyint(1) DEFAULT 0 COMMENT '是否紧急联系人',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工家庭成员表';

-- 员工证件表
DROP TABLE IF EXISTS `oa_employee_certificate`;
CREATE TABLE `oa_employee_certificate` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '员工ID',
  `certificate_type` varchar(50) NOT NULL COMMENT '证件类型',
  `certificate_name` varchar(100) NOT NULL COMMENT '证件名称',
  `certificate_no` varchar(50) DEFAULT NULL COMMENT '证件编号',
  `issue_date` date DEFAULT NULL COMMENT '发证日期',
  `expire_date` date DEFAULT NULL COMMENT '有效期至',
  `issue_org` varchar(100) DEFAULT NULL COMMENT '发证机关',
  `attachment` varchar(500) DEFAULT NULL COMMENT '证件附件',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1有效 2即将过期 3已过期',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_expire_date` (`expire_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工证件表';

-- =============================================
-- 二、会议室管理表
-- =============================================

-- 会议室表
DROP TABLE IF EXISTS `oa_meeting_room`;
CREATE TABLE `oa_meeting_room` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会议室ID',
  `room_name` varchar(50) NOT NULL COMMENT '会议室名称',
  `room_code` varchar(20) DEFAULT NULL COMMENT '会议室编码',
  `location` varchar(100) DEFAULT NULL COMMENT '位置',
  `capacity` int(11) DEFAULT 10 COMMENT '容纳人数',
  `facilities` varchar(500) DEFAULT NULL COMMENT '设备设施JSON',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `manager_id` bigint(20) DEFAULT NULL COMMENT '管理员ID',
  `manager_name` varchar(50) DEFAULT NULL COMMENT '管理员姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_code` (`room_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室表';

-- 会议室预约表
DROP TABLE IF EXISTS `oa_meeting_room_booking`;
CREATE TABLE `oa_meeting_room_booking` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `room_id` bigint(20) NOT NULL COMMENT '会议室ID',
  `room_name` varchar(50) DEFAULT NULL COMMENT '会议室名称',
  `meeting_id` bigint(20) DEFAULT NULL COMMENT '关联会议ID',
  `user_id` bigint(20) NOT NULL COMMENT '预约人ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '预约人姓名',
  `title` varchar(200) NOT NULL COMMENT '会议主题',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `attendee_count` int(11) DEFAULT 0 COMMENT '参会人数',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0待审核 1已确认 2已取消',
  `cancel_reason` varchar(200) DEFAULT NULL COMMENT '取消原因',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室预约表';

-- =============================================
-- 三、文件管理增强表
-- =============================================

-- 文件夹表
DROP TABLE IF EXISTS `oa_folder`;
CREATE TABLE `oa_folder` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件夹ID',
  `folder_name` varchar(100) NOT NULL COMMENT '文件夹名称',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父文件夹ID',
  `owner_id` bigint(20) NOT NULL COMMENT '所有者ID',
  `is_public` tinyint(1) DEFAULT 0 COMMENT '是否公开',
  `permission` tinyint(1) DEFAULT 1 COMMENT '权限：1仅查看 2可编辑 3完全控制',
  `share_ids` varchar(500) DEFAULT NULL COMMENT '共享人ID列表',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件夹表';

-- 修改文件表
ALTER TABLE `oa_file` ADD COLUMN `folder_id` bigint(20) DEFAULT 0 COMMENT '所属文件夹ID' AFTER `file_type`;
ALTER TABLE `oa_file` ADD COLUMN `file_ext` varchar(20) DEFAULT NULL COMMENT '文件扩展名' AFTER `file_type`;
ALTER TABLE `oa_file` ADD COLUMN `onlyoffice_key` varchar(100) DEFAULT NULL COMMENT 'OnlyOffice文档Key' AFTER `version`;

-- 文件版本表
DROP TABLE IF EXISTS `oa_file_version`;
CREATE TABLE `oa_file_version` (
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

-- 文件共享表
DROP TABLE IF EXISTS `oa_file_share`;
CREATE TABLE `oa_file_share` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分享ID',
  `file_id` bigint(20) NOT NULL COMMENT '文件ID',
  `share_code` varchar(20) NOT NULL COMMENT '分享码',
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
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件分享表';

-- =============================================
-- 四、视频会议集成表
-- =============================================

-- 视频会议表
DROP TABLE IF EXISTS `oa_video_conference`;
CREATE TABLE `oa_video_conference` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '视频会议ID',
  `meeting_id` bigint(20) DEFAULT NULL COMMENT '关联会议ID',
  `provider` varchar(20) NOT NULL COMMENT '服务商：tencent/dingtalk/feishu',
  `conference_id` varchar(100) DEFAULT NULL COMMENT '第三方会议ID',
  `conference_no` varchar(50) DEFAULT NULL COMMENT '会议号',
  `host_url` varchar(500) DEFAULT NULL COMMENT '主持人链接',
  `attendee_url` varchar(500) DEFAULT NULL COMMENT '参会人链接',
  `password` varchar(50) DEFAULT NULL COMMENT '会议密码',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0未开始 1进行中 2已结束',
  `creator_id` bigint(20) NOT NULL COMMENT '创建者ID',
  `creator_name` varchar(50) DEFAULT NULL COMMENT '创建者姓名',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_meeting_id` (`meeting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频会议表';

-- =============================================
-- 五、日程分类表
-- =============================================

-- 日程分类表
DROP TABLE IF EXISTS `oa_schedule_category`;
CREATE TABLE `oa_schedule_category` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID，NULL表示系统默认',
  `category_name` varchar(50) NOT NULL COMMENT '分类名称',
  `color` varchar(20) DEFAULT NULL COMMENT '颜色',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `is_default` tinyint(1) DEFAULT 0 COMMENT '是否默认',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日程分类表';

-- 修改日程表添加分类
ALTER TABLE `oa_schedule` ADD COLUMN `category_id` bigint(20) DEFAULT NULL COMMENT '分类ID' AFTER `color`;

-- 插入默认日程分类
INSERT INTO `oa_schedule_category` (`id`, `user_id`, `category_name`, `color`, `sort`, `is_default`) VALUES
(1, NULL, '工作', '#409eff', 1, 1),
(2, NULL, '会议', '#67c23a', 2, 0),
(3, NULL, '个人', '#e6a23c', 3, 0),
(4, NULL, '其他', '#909399', 4, 0);

-- =============================================
-- 六、流程审批关联表（关联Flowable）
-- =============================================

-- 审批记录表添加流程实例ID
ALTER TABLE `oa_approval_record` ADD COLUMN `flowable_process_instance_id` varchar(64) DEFAULT NULL COMMENT 'Flowable流程实例ID' AFTER `flow_id`;
ALTER TABLE `oa_approval_record` ADD COLUMN `flowable_process_definition_key` varchar(64) DEFAULT NULL COMMENT 'Flowable流程定义Key' AFTER `flowable_process_instance_id`;

-- 插入默认会议室
INSERT INTO `oa_meeting_room` (`id`, `room_name`, `room_code`, `location`, `capacity`, `facilities`, `status`, `remark`) VALUES
(1, '第一会议室', 'MR001', 'A栋3楼', 20, '["投影仪","白板","视频会议设备"]', 1, '大会议室，可容纳20人'),
(2, '第二会议室', 'MR002', 'A栋3楼', 10, '["投影仪","白板"]', 1, '中会议室，可容纳10人'),
(3, '第三会议室', 'MR003', 'A栋3楼', 6, '["白板"]', 1, '小会议室，可容纳6人'),
(4, 'VIP会议室', 'MR004', 'B栋5楼', 15, '["投影仪","白板","视频会议设备","茶水服务"]', 1, 'VIP会议室，接待重要客户');

-- =============================================
-- 完成
-- =============================================
SELECT '数据库升级完成！V2.0' AS message;
