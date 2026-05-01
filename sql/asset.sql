-- =============================================
-- 资产管理模块数据库脚本
-- =============================================

USE `oa_system`;

-- 资产主数据表
DROP TABLE IF EXISTS `oa_asset`;
CREATE TABLE `oa_asset` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '资产ID',
  `asset_code` varchar(50) NOT NULL COMMENT '资产编码',
  `asset_name` varchar(100) NOT NULL COMMENT '资产名称',
  `asset_type` tinyint(1) NOT NULL COMMENT '资产类型：1办公设备 2办公家具 3电子设备 4车辆 5其他',
  `brand` varchar(100) DEFAULT NULL COMMENT '品牌',
  `model` varchar(100) DEFAULT NULL COMMENT '型号',
  `specification` varchar(200) DEFAULT NULL COMMENT '规格',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `purchase_date` date DEFAULT NULL COMMENT '购置日期',
  `purchase_price` decimal(12,2) DEFAULT 0 COMMENT '购置价格',
  `supplier` varchar(200) DEFAULT NULL COMMENT '供应商',
  `warranty_period` int(11) DEFAULT 0 COMMENT '保修期(月)',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0闲置 1在用 2维修中 3报废',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '所属部门ID',
  `dept_name` varchar(100) DEFAULT NULL COMMENT '所属部门名称',
  `user_id` bigint(20) DEFAULT NULL COMMENT '使用人ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '使用人姓名',
  `location` varchar(200) DEFAULT NULL COMMENT '存放位置',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '是否删除：0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_asset_code` (`asset_code`),
  KEY `idx_asset_type` (`asset_type`),
  KEY `idx_status` (`status`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产主数据表';

-- 资产操作记录表
DROP TABLE IF EXISTS `oa_asset_record`;
CREATE TABLE `oa_asset_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `asset_id` bigint(20) NOT NULL COMMENT '资产ID',
  `asset_code` varchar(50) DEFAULT NULL COMMENT '资产编码',
  `asset_name` varchar(100) DEFAULT NULL COMMENT '资产名称',
  `operation_type` tinyint(1) NOT NULL COMMENT '操作类型：1领用 2归还 3维修 4报废',
  `operator_id` bigint(20) NOT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `from_user_id` bigint(20) DEFAULT NULL COMMENT '原使用人ID',
  `from_user_name` varchar(50) DEFAULT NULL COMMENT '原使用人姓名',
  `to_user_id` bigint(20) DEFAULT NULL COMMENT '新使用人ID',
  `to_user_name` varchar(50) DEFAULT NULL COMMENT '新使用人姓名',
  `reason` varchar(500) DEFAULT NULL COMMENT '操作原因',
  `cost` decimal(12,2) DEFAULT 0 COMMENT '费用(维修费用)',
  `result` varchar(500) DEFAULT NULL COMMENT '处理结果',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0待处理 1已完成',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_asset_id` (`asset_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_operator_id` (`operator_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产操作记录表';

-- 插入资产菜单权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `permission_type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(100, 0, '资产管理', 'asset', 1, '/asset', 'Layout', 'el-icon-box', 9, 1, 1),
(101, 100, '资产主数据', 'asset:main', 1, '/asset/main', 'asset/main/index', 'el-icon-files', 1, 1, 1),
(102, 100, '资产操作', 'asset:record', 1, '/asset/record', 'asset/record/index', 'el-icon-document-checked', 2, 1, 1);

-- 为超级管理员分配资产权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 100), (1, 101), (1, 102);

-- 为普通员工分配资产查看权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(4, 100), (4, 101), (4, 102);

-- 为部门负责人分配资产权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(3, 100), (3, 101), (3, 102);

SELECT '资产管理模块数据库初始化完成！' AS message;
