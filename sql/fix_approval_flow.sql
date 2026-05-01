-- 审批流程测试数据修复脚本
-- 确保有可用的审批流程和节点数据

-- 首先检查是否有请假审批流程，如果没有则创建
INSERT INTO `oa_approval_flow` (`id`, `flow_name`, `type_id`, `description`, `status`, `version`)
SELECT 1, '请假审批流程', 1, '员工请假申请审批流程', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_flow` WHERE `id` = 1);

-- 插入审批节点（如果不存在）
INSERT INTO `oa_approval_node` (`id`, `flow_id`, `node_name`, `node_type`, `node_mode`, `approver_type`, `approver_ids`, `sort`, `timeout_hours`)
SELECT 1, 1, '部门负责人审批', 1, 1, 2, NULL, 1, 24
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_node` WHERE `id` = 1);

INSERT INTO `oa_approval_node` (`id`, `flow_id`, `node_name`, `node_type`, `node_mode`, `approver_type`, `approver_ids`, `sort`, `timeout_hours`)
SELECT 2, 1, '抄送人事', 2, 5, 1, '[1]', 2, 0
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_node` WHERE `id` = 2);

-- 插入加班审批流程（如果不存在）
INSERT INTO `oa_approval_flow` (`id`, `flow_name`, `type_id`, `description`, `status`, `version`)
SELECT 2, '加班审批流程', 2, '员工加班申请审批流程', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_flow` WHERE `id` = 2);

INSERT INTO `oa_approval_node` (`id`, `flow_id`, `node_name`, `node_type`, `node_mode`, `approver_type`, `approver_ids`, `sort`, `timeout_hours`)
SELECT 3, 2, '部门负责人审批', 1, 1, 2, NULL, 1, 24
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_node` WHERE `id` = 3);

-- 插入出差审批流程（如果不存在）
INSERT INTO `oa_approval_flow` (`id`, `flow_name`, `type_id`, `description`, `status`, `version`)
SELECT 3, '出差审批流程', 3, '员工出差申请审批流程', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_flow` WHERE `id` = 3);

INSERT INTO `oa_approval_node` (`id`, `flow_id`, `node_name`, `node_type`, `node_mode`, `approver_type`, `approver_ids`, `sort`, `timeout_hours`)
SELECT 4, 3, '部门负责人审批', 1, 1, 2, NULL, 1, 24
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_node` WHERE `id` = 4);

-- 插入报销审批流程（如果不存在）
INSERT INTO `oa_approval_flow` (`id`, `flow_name`, `type_id`, `description`, `status`, `version`)
SELECT 4, '报销审批流程', 4, '员工报销申请审批流程', 1, 1
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_flow` WHERE `id` = 4);

INSERT INTO `oa_approval_node` (`id`, `flow_id`, `node_name`, `node_type`, `node_mode`, `approver_type`, `approver_ids`, `sort`, `timeout_hours`)
SELECT 5, 4, '财务审批', 1, 1, 1, '[1]', 1, 48
WHERE NOT EXISTS (SELECT 1 FROM `oa_approval_node` WHERE `id` = 5);

-- 确保业务类型字段正确
UPDATE `oa_approval_flow` SET `business_type` = 'LEAVE' WHERE `id` = 1 AND (`business_type` IS NULL OR `business_type` = '');
UPDATE `oa_approval_flow` SET `business_type` = 'OVERTIME' WHERE `id` = 2 AND (`business_type` IS NULL OR `business_type` = '');
UPDATE `oa_approval_flow` SET `business_type` = 'TRAVEL' WHERE `id` = 3 AND (`business_type` IS NULL OR `business_type` = '');
UPDATE `oa_approval_flow` SET `business_type` = 'EXPENSE' WHERE `id` = 4 AND (`business_type` IS NULL OR `business_type` = '');

-- 添加业务类型字段（如果不存在）
-- ALTER TABLE `oa_approval_flow` ADD COLUMN IF NOT EXISTS `business_type` varchar(50) DEFAULT NULL COMMENT '业务类型' AFTER `type_id`;

-- 更新现有节点的node_mode字段
UPDATE `oa_approval_node` SET `node_mode` = 1 WHERE `node_mode` IS NULL AND `node_type` = 1;
UPDATE `oa_approval_node` SET `node_mode` = 5 WHERE `node_mode` IS NULL AND `node_type` = 2;

-- 确保admin用户(ID=1)存在且有正确的数据
UPDATE `sys_user` SET `user_type` = 3 WHERE `id` = 1;

-- 确保部门有正确的负责人
UPDATE `sys_department` SET `leader_id` = 1 WHERE `leader_id` IS NULL LIMIT 1;
