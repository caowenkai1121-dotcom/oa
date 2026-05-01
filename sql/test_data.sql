-- =============================================
-- 企业OA系统测试数据
-- 版本：2.0
-- 说明：包含测试用户、部门、岗位、审批流程等数据
-- =============================================

USE `oa_system`;

-- =============================================
-- 一、部门数据
-- =============================================

-- 清空现有部门数据（保留ID=1的总公司）
DELETE FROM `sys_department` WHERE id > 1;

-- 插入部门数据
INSERT INTO `sys_department` (`id`, `parent_id`, `dept_name`, `dept_code`, `leader_id`, `phone`, `email`, `sort`, `status`) VALUES
(2, 1, '技术研发部', 'TECH', NULL, '010-12345002', 'tech@company.com', 1, 1),
(3, 1, '市场营销部', 'MARKET', NULL, '010-12345003', 'market@company.com', 2, 1),
(4, 1, '人力资源部', 'HR', NULL, '010-12345004', 'hr@company.com', 3, 1),
(5, 1, '财务管理部', 'FINANCE', NULL, '010-12345005', 'finance@company.com', 4, 1),
(6, 1, '行政后勤部', 'ADMIN', NULL, '010-12345006', 'admin@company.com', 5, 1),
(7, 2, '前端开发组', 'TECH-FE', NULL, NULL, NULL, 1, 1),
(8, 2, '后端开发组', 'TECH-BE', NULL, NULL, NULL, 2, 1),
(9, 2, '测试组', 'TECH-QA', NULL, NULL, NULL, 3, 1);

-- =============================================
-- 二、岗位数据
-- =============================================

-- 清空现有岗位数据
DELETE FROM `sys_position`;

-- 插入岗位数据
INSERT INTO `sys_position` (`id`, `position_name`, `position_code`, `dept_id`, `description`, `sort`, `status`) VALUES
(1, '总经理', 'GM', 1, '公司总经理', 1, 1),
(2, '副总经理', 'VGM', 1, '公司副总经理', 2, 1),
(3, '部门经理', 'DM', NULL, '部门负责人', 3, 1),
(4, '技术总监', 'CTO', 2, '技术部门负责人', 4, 1),
(5, '前端工程师', 'FE', 7, '前端开发工程师', 5, 1),
(6, '后端工程师', 'BE', 8, '后端开发工程师', 6, 1),
(7, '测试工程师', 'QA', 9, '测试工程师', 7, 1),
(8, '市场经理', 'MM', 3, '市场部门负责人', 8, 1),
(9, '市场专员', 'MC', 3, '市场推广专员', 9, 1),
(10, '人事经理', 'HRM', 4, '人事部门负责人', 10, 1),
(11, '人事专员', 'HC', 4, '人事专员', 11, 1),
(12, '财务经理', 'FM', 5, '财务部门负责人', 12, 1),
(13, '财务专员', 'FC', 5, '财务专员', 13, 1),
(14, '行政经理', 'AM', 6, '行政部门负责人', 14, 1),
(15, '行政专员', 'AC', 6, '行政专员', 15, 1);

-- =============================================
-- 三、用户数据
-- =============================================

-- 密码统一为：123456，使用BCrypt加密
-- $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe

-- 清空现有用户数据（保留admin）
DELETE FROM `sys_user` WHERE id > 1;
DELETE FROM `sys_user_role` WHERE user_id > 1;

-- 插入用户数据
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `email`, `phone`, `gender`, `status`, `dept_id`, `position_id`, `user_type`, `entry_date`, `remark`) VALUES
-- 公司领导
(2, 'zhangzong', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '张总', 'zhangzong@company.com', '13800000001', 1, 1, 1, 1, 3, '2020-01-01', '公司总经理'),
(3, 'lizong', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '李总', 'lizong@company.com', '13800000002', 1, 1, 1, 2, 3, '2020-03-01', '公司副总经理'),

-- 技术部
(4, 'wanggong', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '王工', 'wanggong@company.com', '13800000003', 1, 1, 2, 4, 2, '2020-06-01', '技术总监'),
(5, 'zhaosan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '赵三', 'zhaosan@company.com', '13800000004', 1, 1, 7, 5, 1, '2021-03-01', '前端工程师'),
(6, 'qiansi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '钱四', 'qiansi@company.com', '13800000005', 1, 1, 8, 6, 1, '2021-05-01', '后端工程师'),
(7, 'sunwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '孙五', 'sunwu@company.com', '13800000006', 2, 1, 9, 7, 1, '2021-06-01', '测试工程师'),

-- 市场部
(8, 'zhouliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '周经理', 'zhouliu@company.com', '13800000007', 1, 1, 3, 8, 2, '2020-08-01', '市场经理'),
(9, 'wuqi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '吴七', 'wuqi@company.com', '13800000008', 1, 1, 3, 9, 1, '2021-07-01', '市场专员'),

-- 人事部
(10, 'zhengba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '郑经理', 'zhengba@company.com', '13800000009', 2, 1, 4, 10, 2, '2020-09-01', '人事经理'),
(11, 'wangjiu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '王九', 'wangjiu@company.com', '13800000010', 1, 1, 4, 11, 1, '2021-08-01', '人事专员'),

-- 财务部
(12, 'chenlaoshi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '陈经理', 'chenlaoshi@company.com', '13800000011', 2, 1, 5, 12, 2, '2020-10-01', '财务经理'),
(13, 'liushi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '刘十', 'liushi@company.com', '13800000012', 1, 1, 5, 13, 1, '2021-09-01', '财务专员'),

-- 行政部
(14, 'huangshiyi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '黄经理', 'huangshiyi@company.com', '13800000013', 1, 1, 6, 14, 2, '2020-11-01', '行政经理'),
(15, 'linshier', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z9qA2Qv.C3p4YhKr8pLwXKCe', '林十二', 'linshier@company.com', '13800000014', 2, 1, 6, 15, 1, '2021-10-01', '行政专员');

-- 更新部门负责人
UPDATE `sys_department` SET `leader_id` = 2 WHERE `id` = 1;
UPDATE `sys_department` SET `leader_id` = 4 WHERE `id` = 2;
UPDATE `sys_department` SET `leader_id` = 8 WHERE `id` = 3;
UPDATE `sys_department` SET `leader_id` = 10 WHERE `id` = 4;
UPDATE `sys_department` SET `leader_id` = 12 WHERE `id` = 5;
UPDATE `sys_department` SET `leader_id` = 14 WHERE `id` = 6;

-- 插入用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(2, 1),  -- 张总 - 超级管理员
(3, 2),  -- 李总 - 管理员
(4, 3),  -- 王工 - 部门负责人
(8, 3),  -- 周经理 - 部门负责人
(10, 3), -- 郑经理 - 部门负责人
(12, 3), -- 陈经理 - 部门负责人
(14, 3), -- 黄经理 - 部门负责人
(5, 4),  -- 赵三 - 普通员工
(6, 4),  -- 钱四 - 普通员工
(7, 4),  -- 孙五 - 普通员工
(9, 4),  -- 吴七 - 普通员工
(11, 4), -- 王九 - 普通员工
(13, 4), -- 刘十 - 普通员工
(15, 4); -- 林十二 - 普通员工

-- =============================================
-- 四、流程模板数据
-- =============================================

-- 插入请假流程模板
INSERT INTO `oa_flow_template` (`id`, `template_name`, `template_code`, `business_type`, `description`, `flow_config`, `form_config`, `status`, `is_default`) VALUES
(1, '请假审批流程', 'LEAVE_FLOW', 'LEAVE', '员工请假申请审批流程',
'{"nodes":[{"id":"node1","name":"部门负责人审批","nodeMode":1,"approverType":2,"approverIds":[],"sort":1},{"id":"node2","name":"人事审批","nodeMode":1,"approverType":1,"approverIds":[10,11],"sort":2},{"id":"node3","name":"抄送人事备案","nodeMode":5,"approverType":1,"approverIds":[10,11],"sort":3}]}',
'{"fields":[{"field":"leaveType","label":"请假类型","type":"select","options":[{"value":1,"label":"事假"},{"value":2,"label":"病假"},{"value":3,"label":"年假"},{"value":4,"label":"婚假"},{"value":5,"label":"产假"},{"value":6,"label":"陪产假"},{"value":7,"label":"丧假"},{"value":8,"label":"其他"}],"required":true},{"field":"startDate","label":"开始时间","type":"datetime","required":true},{"field":"endDate","label":"结束时间","type":"datetime","required":true},{"field":"duration","label":"时长(天)","type":"number","required":true},{"field":"reason","label":"请假原因","type":"textarea","required":true},{"field":"attachment","label":"附件","type":"file","required":false}]}',
1, 1),

(2, '加班审批流程', 'OVERTIME_FLOW', 'OVERTIME', '员工加班申请审批流程',
'{"nodes":[{"id":"node1","name":"部门负责人审批","nodeMode":1,"approverType":2,"approverIds":[],"sort":1},{"id":"node2","name":"人事审批","nodeMode":1,"approverType":1,"approverIds":[10,11],"sort":2}]}',
'{"fields":[{"field":"overtimeType","label":"加班类型","type":"select","options":[{"value":1,"label":"工作日加班"},{"value":2,"label":"周末加班"},{"value":3,"label":"节假日加班"}],"required":true},{"field":"startTime","label":"开始时间","type":"datetime","required":true},{"field":"endTime","label":"结束时间","type":"datetime","required":true},{"field":"duration","label":"时长(小时)","type":"number","required":true},{"field":"reason","label":"加班原因","type":"textarea","required":true},{"field":"compensateType","label":"补偿方式","type":"radio","options":[{"value":1,"label":"调休"},{"value":2,"label":"加班费"}],"required":true}]}',
1, 1),

(3, '出差审批流程', 'TRAVEL_FLOW', 'TRAVEL', '员工出差申请审批流程',
'{"nodes":[{"id":"node1","name":"部门负责人审批","nodeMode":1,"approverType":2,"approverIds":[],"sort":1},{"id":"node2","name":"总经理审批","nodeMode":3,"approverType":1,"approverIds":[2,3],"sort":2},{"id":"node3","name":"财务备案","nodeMode":5,"approverType":1,"approverIds":[12,13],"sort":3}]}',
'{"fields":[{"field":"destination","label":"出差目的地","type":"text","required":true},{"field":"startDate","label":"开始日期","type":"date","required":true},{"field":"endDate","label":"结束日期","type":"date","required":true},{"field":"duration","label":"出差天数","type":"number","required":true},{"field":"reason","label":"出差事由","type":"textarea","required":true},{"field":"companions","label":"随行人员","type":"user","required":false},{"field":"budget","label":"费用预算","type":"number","required":false}]}',
1, 1),

(4, '报销审批流程', 'EXPENSE_FLOW', 'EXPENSE', '费用报销审批流程',
'{"nodes":[{"id":"node1","name":"部门负责人审批","nodeMode":1,"approverType":2,"approverIds":[],"sort":1},{"id":"node2","name":"财务审批","nodeMode":2,"approverType":1,"approverIds":[12,13],"sort":2}]}',
'{"fields":[{"field":"expenseType","label":"报销类型","type":"select","options":[{"value":1,"label":"差旅费"},{"value":2,"label":"交通费"},{"value":3,"label":"餐饮费"},{"value":4,"label":"办公费"},{"value":5,"label":"其他"}],"required":true},{"field":"amount","label":"报销金额","type":"number","required":true},{"field":"reason","label":"报销事由","type":"textarea","required":true},{"field":"attachments","label":"发票附件","type":"file","required":true,"multiple":true}]}',
1, 1),

(5, '采购审批流程', 'PURCHASE_FLOW', 'PURCHASE', '物品采购申请审批流程',
'{"nodes":[{"id":"node1","name":"部门负责人审批","nodeMode":1,"approverType":2,"approverIds":[],"sort":1},{"id":"node2","name":"行政审批","nodeMode":1,"approverType":1,"approverIds":[14,15],"sort":2},{"id":"node3","name":"财务审批","nodeMode":1,"approverType":1,"approverIds":[12,13],"sort":3}]}',
'{"fields":[{"field":"purchaseType","label":"采购类型","type":"select","options":[{"value":1,"label":"办公用品"},{"value":2,"label":"设备"},{"value":3,"label":"其他"}],"required":true},{"field":"items","label":"采购物品","type":"table","columns":[{"field":"name","label":"物品名称"},{"field":"spec","label":"规格型号"},{"field":"quantity","label":"数量"},{"field":"unitPrice","label":"单价"},{"field":"totalPrice","label":"总价"}],"required":true},{"field":"totalAmount","label":"总金额","type":"number","required":true},{"field":"reason","label":"采购原因","type":"textarea","required":true}]}',
1, 1);

-- =============================================
-- 五、审批流程数据
-- =============================================

-- 插入审批流程（基于模板）
INSERT INTO `oa_approval_flow` (`id`, `flow_name`, `type_id`, `description`, `flow_config`, `form_config`, `status`) VALUES
(1, '请假审批流程', 1, '员工请假申请审批流程',
(SELECT flow_config FROM oa_flow_template WHERE id = 1),
(SELECT form_config FROM oa_flow_template WHERE id = 1), 1),
(2, '加班审批流程', 2, '员工加班申请审批流程',
(SELECT flow_config FROM oa_flow_template WHERE id = 2),
(SELECT form_config FROM oa_flow_template WHERE id = 2), 1),
(3, '出差审批流程', 3, '员工出差申请审批流程',
(SELECT flow_config FROM oa_flow_template WHERE id = 3),
(SELECT form_config FROM oa_flow_template WHERE id = 3), 1),
(4, '报销审批流程', 4, '费用报销审批流程',
(SELECT flow_config FROM oa_flow_template WHERE id = 4),
(SELECT form_config FROM oa_flow_template WHERE id = 4), 1),
(5, '采购审批流程', 5, '物品采购申请审批流程',
(SELECT flow_config FROM oa_flow_template WHERE id = 5),
(SELECT form_config FROM oa_flow_template WHERE id = 5), 1);

-- =============================================
-- 完成
-- =============================================
SELECT '测试数据初始化完成！' AS message;
SELECT '测试账号密码统一为：123456' AS 提示;
