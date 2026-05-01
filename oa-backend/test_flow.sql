-- 检查流程数据
SELECT id, flow_name, status FROM oa_approval_flow LIMIT 5;

-- 检查节点数据
SELECT id, flow_id, node_name, node_type, approver_type, approver_ids, condition_expr 
FROM oa_approval_node 
WHERE flow_id IN (SELECT id FROM oa_approval_flow LIMIT 5)
ORDER BY flow_id, sort;
