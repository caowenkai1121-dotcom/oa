-- =============================================
-- 企业OA系统 - 表单模块数据库表结构
-- 创建时间：2026
-- 说明：与企业现有OA系统无缝集成
-- =============================================

USE `oa_system`;

-- =============================================
-- 一、表单分类表
-- =============================================
DROP TABLE IF EXISTS `oa_form_category`;
CREATE TABLE `oa_form_category` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父分类ID',
  `category_name` varchar(50) NOT NULL COMMENT '分类名称',
  `category_code` varchar(50) DEFAULT NULL COMMENT '分类编码',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单分类表';

-- =============================================
-- 二、表单模板表
-- =============================================
DROP TABLE IF EXISTS `oa_form_template`;
CREATE TABLE `oa_form_template` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `category_id` bigint(20) DEFAULT NULL COMMENT '分类ID',
  `form_name` varchar(100) NOT NULL COMMENT '表单名称',
  `form_code` varchar(50) DEFAULT NULL COMMENT '表单编码',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `form_config` longtext COMMENT '表单配置JSON（包含组件布局等）',
  `form_schema` longtext COMMENT '表单数据结构JSON Schema',
  `print_template` longtext COMMENT '打印模板HTML',
  `flow_id` bigint(20) DEFAULT NULL COMMENT '关联审批流程ID',
  `version` int(11) DEFAULT 1 COMMENT '当前版本号',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0草稿 1已发布 2已停用',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `is_system` tinyint(1) DEFAULT 0 COMMENT '是否系统表单：0否 1是',
  `form_type` tinyint(1) DEFAULT 1 COMMENT '表单类型：1普通表单 2流程表单',
  `submit_tip` varchar(200) DEFAULT NULL COMMENT '提交提示语',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_form_code` (`form_code`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_flow_id` (`flow_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单模板表';

-- =============================================
-- 三、表单组件配置表（已废弃，配置直接存在form_config中）
-- =============================================
-- DROP TABLE IF EXISTS `oa_form_component`;
-- CREATE TABLE `oa_form_component` (
--   `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '组件ID',
--   `template_id` bigint(20) NOT NULL COMMENT '模板ID',
--   `component_type` varchar(50) NOT NULL COMMENT '组件类型',
--   `component_name` varchar(50) NOT NULL COMMENT '组件名称',
--   `field_name` varchar(50) NOT NULL COMMENT '字段名',
--   `label` varchar(100) DEFAULT NULL COMMENT '标签',
--   `placeholder` varchar(200) DEFAULT NULL COMMENT '占位提示',
--   `default_value` varchar(500) DEFAULT NULL COMMENT '默认值',
--   `required` tinyint(1) DEFAULT 0 COMMENT '是否必填',
--   `readonly` tinyint(1) DEFAULT 0 COMMENT '是否只读',
--   `hidden` tinyint(1) DEFAULT 0 COMMENT '是否隐藏',
--   `validation` varchar(500) DEFAULT NULL COMMENT '校验规则JSON',
--   `props` text COMMENT '组件属性JSON',
--   `layout` varchar(200) DEFAULT NULL COMMENT '布局配置JSON',
--   `sort` int(11) DEFAULT 0 COMMENT '排序',
--   `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
--   `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
--   PRIMARY KEY (`id`),
--   KEY `idx_template_id` (`template_id`),
--   KEY `idx_field_name` (`field_name`)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单组件配置表';

-- =============================================
-- 四、表单实例表（填报表单）
-- =============================================
DROP TABLE IF EXISTS `oa_form_instance`;
CREATE TABLE `oa_form_instance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '实例ID',
  `template_id` bigint(20) NOT NULL COMMENT '模板ID',
  `form_no` varchar(50) DEFAULT NULL COMMENT '表单单号',
  `title` varchar(200) DEFAULT NULL COMMENT '表单标题',
  `applicant_id` bigint(20) NOT NULL COMMENT '申请人ID',
  `applicant_name` varchar(50) DEFAULT NULL COMMENT '申请人姓名',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '申请部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '申请部门名称',
  `form_data` longtext COMMENT '表单数据JSON',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0草稿 1待审批 2审批中 3已通过 4已拒绝 5已撤回',
  `approval_record_id` bigint(20) DEFAULT NULL COMMENT '关联审批记录ID',
  `version` int(11) DEFAULT 1 COMMENT '表单版本',
  `is_urgent` tinyint(1) DEFAULT 0 COMMENT '是否紧急：0否 1是',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_form_no` (`form_no`),
  KEY `idx_template_id` (`template_id`),
  KEY `idx_applicant_id` (`applicant_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`),
  KEY `idx_approval_record_id` (`approval_record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单实例表';

-- =============================================
-- 五、表单数据历史表（用于版本追溯）
-- =============================================
DROP TABLE IF EXISTS `oa_form_data_history`;
CREATE TABLE `oa_form_data_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `instance_id` bigint(20) NOT NULL COMMENT '实例ID',
  `form_data` longtext COMMENT '表单数据JSON',
  `version` int(11) DEFAULT 1 COMMENT '版本号',
  `operate_type` tinyint(1) DEFAULT 1 COMMENT '操作类型：1创建 2修改 3提交 4撤回',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_instance_id` (`instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单数据历史表';

-- =============================================
-- 六、表单附件表
-- =============================================
DROP TABLE IF EXISTS `oa_form_attachment`;
CREATE TABLE `oa_form_attachment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `instance_id` bigint(20) NOT NULL COMMENT '实例ID',
  `field_name` varchar(50) DEFAULT NULL COMMENT '字段名',
  `file_name` varchar(200) NOT NULL COMMENT '文件名称',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小(字节)',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型',
  `upload_by` bigint(20) DEFAULT NULL COMMENT '上传人ID',
  `upload_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`),
  KEY `idx_instance_id` (`instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单附件表';

-- =============================================
-- 七、表单版本表（模板版本管理）
-- =============================================
DROP TABLE IF EXISTS `oa_form_version`;
CREATE TABLE `oa_form_version` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `template_id` bigint(20) NOT NULL COMMENT '模板ID',
  `version` int(11) NOT NULL COMMENT '版本号',
  `form_config` longtext COMMENT '表单配置JSON',
  `form_schema` longtext COMMENT '表单数据结构JSON',
  `print_template` longtext COMMENT '打印模板HTML',
  `change_log` varchar(500) DEFAULT NULL COMMENT '变更说明',
  `publish_by` bigint(20) DEFAULT NULL COMMENT '发布人ID',
  `publish_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1启用 0禁用',
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`),
  UNIQUE KEY `uk_template_version` (`template_id`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单版本表';

-- =============================================
-- 八、表单操作日志表
-- =============================================
DROP TABLE IF EXISTS `oa_form_log`;
CREATE TABLE `oa_form_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `instance_id` bigint(20) DEFAULT NULL COMMENT '实例ID',
  `template_id` bigint(20) DEFAULT NULL COMMENT '模板ID',
  `operate_type` tinyint(1) NOT NULL COMMENT '操作类型：1创建 2编辑 3提交 4撤回 5审批 6删除 7导出 8打印',
  `operate_desc` varchar(200) DEFAULT NULL COMMENT '操作描述',
  `before_data` longtext COMMENT '操作前数据JSON',
  `after_data` longtext COMMENT '操作后数据JSON',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_instance_id` (`instance_id`),
  KEY `idx_template_id` (`template_id`),
  KEY `idx_operator_id` (`operator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单操作日志表';

-- =============================================
-- 九、表单权限配置表
-- =============================================
DROP TABLE IF EXISTS `oa_form_permission`;
CREATE TABLE `oa_form_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `template_id` bigint(20) NOT NULL COMMENT '模板ID',
  `permission_type` tinyint(1) NOT NULL COMMENT '权限类型：1可发起 2可管理 3可查看',
  `target_type` tinyint(1) NOT NULL COMMENT '对象类型：1全员 2部门 3角色 4指定人员',
  `target_id` bigint(20) DEFAULT NULL COMMENT '对象ID（部门ID/角色ID/用户ID）',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`),
  UNIQUE KEY `uk_template_permission` (`template_id`, `permission_type`, `target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单权限配置表';

-- =============================================
-- 十、表单模板SQL查询配置表（用于数据联动）
-- =============================================
DROP TABLE IF EXISTS `oa_form_datasource`;
CREATE TABLE `oa_form_datasource` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `template_id` bigint(20) NOT NULL COMMENT '模板ID',
  `datasource_name` varchar(100) NOT NULL COMMENT '数据源名称',
  `datasource_code` varchar(50) NOT NULL COMMENT '数据源编码',
  `datasource_type` tinyint(1) DEFAULT 1 COMMENT '数据源类型：1SQL查询 2API接口',
  `query_sql` text COMMENT 'SQL查询语句',
  `api_url` varchar(500) DEFAULT NULL COMMENT 'API地址',
  `api_method` varchar(10) DEFAULT 'GET' COMMENT '请求方法',
  `api_params` text COMMENT 'API参数JSON',
  `cache_time` int(11) DEFAULT 0 COMMENT '缓存时间(秒)，0不缓存',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_by` bigint(20) DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_template_id` (`template_id`),
  UNIQUE KEY `uk_template_datasource` (`template_id`, `datasource_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单数据源配置表';

-- =============================================
-- 十一、表单打印记录表
-- =============================================
DROP TABLE IF EXISTS `oa_form_print_log`;
CREATE TABLE `oa_form_print_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `instance_id` bigint(20) NOT NULL COMMENT '实例ID',
  `print_by` bigint(20) NOT NULL COMMENT '打印人ID',
  `print_name` varchar(50) DEFAULT NULL COMMENT '打印人姓名',
  `print_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '打印时间',
  `print_type` tinyint(1) DEFAULT 1 COMMENT '打印类型：1PDF 2Excel 3直接打印',
  PRIMARY KEY (`id`),
  KEY `idx_instance_id` (`instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表单打印记录表';

-- =============================================
-- 十二、初始化数据
-- =============================================

-- 插入默认表单分类
INSERT INTO `oa_form_category` (`id`, `parent_id`, `category_name`, `category_code`, `icon`, `sort`, `status`, `remark`) VALUES
(1, 0, '行政办公', 'ADMIN', 'Document', 1, 1, '行政相关表单'),
(2, 0, '人事管理', 'HR', 'User', 2, 1, '人事相关表单'),
(3, 0, '财务管理', 'FINANCE', 'Money', 3, 1, '财务相关表单'),
(4, 0, '采购管理', 'PURCHASE', 'ShoppingCart', 4, 1, '采购相关表单'),
(5, 0, '资产管理', 'ASSET', 'Box', 5, 1, '资产相关表单'),
(6, 0, '其他表单', 'OTHER', 'Files', 99, 1, '其他类型表单');

-- 插入权限菜单（表单模块）- 使用更大的ID避免冲突
INSERT INTO `sys_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
-- 表单管理主菜单
(200, 0, '表单管理', 'form', 1, '/form', 'Layout', 'Tickets', 4, 1, 1),
(201, 200, '表单分类', 'form:category', 1, '/form/category', 'form/category/index', 'Folder', 1, 1, 1),
(202, 200, '表单模板', 'form:template', 1, '/form/template', 'form/template/index', 'Document', 2, 1, 1),
(203, 200, '表单设计', 'form:design', 1, '/form/design', 'form/design/index', 'Edit', 3, 0, 1),
(204, 200, '表单填报', 'form:fill', 1, '/form/fill', 'form/fill/index', 'EditPen', 4, 0, 1),
-- 表单数据中心
(210, 200, '数据中心', 'form:data', 1, '/form/data', 'Layout', 'DataAnalysis', 5, 1, 1),
(211, 210, '我发起的', 'form:mine', 1, '/form/mine', 'form/mine/index', 'User', 1, 1, 1),
(212, 210, '待我审批', 'form:todo', 1, '/form/todo', 'form/todo/index', 'Bell', 2, 1, 1),
(213, 210, '抄送我的', 'form:cc', 1, '/form/cc', 'form/cc/index', 'Message', 3, 1, 1),
(214, 210, '数据查询', 'form:list', 1, '/form/list', 'form/list/index', 'Search', 4, 1, 1),
(215, 210, '数据统计', 'form:statistics', 1, '/form/statistics', 'form/statistics/index', 'TrendCharts', 5, 1, 1),
-- 表单详情页（隐藏）
(216, 200, '表单详情', 'form:detail', 1, '/form/detail', 'form/detail/index', 'Document', 99, 0, 1);

-- 为超级管理员分配表单模块权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` WHERE `id` >= 200 AND `id` < 300;

-- 为普通员工分配基本表单权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(4, 201), (4, 202), (4, 204),
(4, 211), (4, 212), (4, 213), (4, 214), (4, 215), (4, 216);

-- 为部门负责人分配表单权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(3, 201), (3, 202), (3, 203), (3, 204),
(3, 211), (3, 212), (3, 213), (3, 214), (3, 215), (3, 216);

-- =============================================
-- 完成
-- =============================================
SELECT '表单模块数据库表结构创建完成！' AS message;
