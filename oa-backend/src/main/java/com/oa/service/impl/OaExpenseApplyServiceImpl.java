package com.oa.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.ExpenseApplyDTO;
import com.oa.entity.*;
import com.oa.exception.BusinessException;
import com.oa.mapper.*;
import com.oa.service.OaExpenseApplyService;
import com.oa.vo.ExpenseApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报销申请服务实现
 */
@Service
public class OaExpenseApplyServiceImpl extends ServiceImpl<OaExpenseApplyMapper, OaExpenseApply>
        implements OaExpenseApplyService {

    @Autowired private OaApprovalFlowMapper flowMapper;
    @Autowired private OaApprovalNodeMapper nodeMapper;
    @Autowired private OaApprovalRecordMapper recordMapper;
    @Autowired private OaApprovalTaskMapper taskMapper;
    @Autowired private OaApprovalLogMapper logMapper;
    @Autowired private SysUserMapper userMapper;
    @Autowired private SysDepartmentMapper deptMapper;

    private static final Map<Integer, String> EXPENSE_TYPE_MAP = new HashMap<>();
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();
    static {
        EXPENSE_TYPE_MAP.put(1, "差旅费"); EXPENSE_TYPE_MAP.put(2, "交通费");
        EXPENSE_TYPE_MAP.put(3, "餐饮费"); EXPENSE_TYPE_MAP.put(4, "办公费"); EXPENSE_TYPE_MAP.put(5, "其他");
        STATUS_MAP.put(0, "待提交"); STATUS_MAP.put(1, "审批中"); STATUS_MAP.put(2, "已通过");
        STATUS_MAP.put(3, "已拒绝"); STATUS_MAP.put(4, "已撤回"); STATUS_MAP.put(5, "已退回");
    }

    @Override
    public IPage<ExpenseApplyVO> getUserPage(Page<ExpenseApplyVO> page, Long userId) {
        IPage<ExpenseApplyVO> result = baseMapper.selectUserPage(page, userId);
        result.getRecords().forEach(vo -> {
            vo.setExpenseTypeText(EXPENSE_TYPE_MAP.getOrDefault(vo.getExpenseType(), "未知"));
            vo.setStatusText(STATUS_MAP.getOrDefault(vo.getStatus(), "未知"));
        });
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApply(ExpenseApplyDTO dto, Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException("用户不存在");

        OaApprovalFlow flow = dto.getFlowId() != null ? flowMapper.selectById(dto.getFlowId()) : flowMapper.selectByBusinessType("EXPENSE");
        if (flow == null) throw new BusinessException("未找到报销审批流程");

        OaExpenseApply apply = new OaExpenseApply();
        apply.setApplicantId(userId);
        apply.setFlowId(flow.getId());
        apply.setExpenseType(dto.getExpenseType());
        apply.setAmount(dto.getAmount());
        apply.setReason(dto.getReason());
        if (dto.getAttachments() != null && !dto.getAttachments().isEmpty()) {
            apply.setAttachments(com.alibaba.fastjson2.JSON.toJSONString(dto.getAttachments()));
        }
        apply.setStatus(dto.getSubmitNow() ? 1 : 0);
        save(apply);

        OaApprovalRecord record = new OaApprovalRecord();
        record.setBusinessType("EXPENSE");
        record.setBusinessId(apply.getId());
        record.setFlowId(flow.getId());
        record.setFlowName(flow.getFlowName());
        record.setApplicantId(userId);
        record.setApplicantName(user.getRealName());
        record.setDeptId(user.getDeptId());
        if (user.getDeptId() != null) {
            SysDepartment dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) record.setDeptName(dept.getDeptName());
        }
        record.setTitle(EXPENSE_TYPE_MAP.getOrDefault(dto.getExpenseType(), "报销") + "申请 - " + user.getRealName());
        record.setContent(dto.getReason());
        record.setUrgentLevel(dto.getUrgentLevel() != null ? dto.getUrgentLevel() : 1);
        record.setStatus(dto.getSubmitNow() ? 1 : 0);
        record.setCurrentNode(1);
        if (dto.getSubmitNow()) record.setSubmitTime(LocalDateTime.now());
        recordMapper.insert(record);

        if (dto.getSubmitNow()) {
            createFirstTask(record, flow);
            OaApprovalLog log = new OaApprovalLog();
            log.setRecordId(record.getId());
            log.setOperatorId(userId);
            log.setOperatorName(user.getRealName());
            log.setAction(7);
            logMapper.insert(log);
        }

        return apply.getId();
    }

    /**
     * 创建第一个审批任务
     */
    private void createFirstTask(OaApprovalRecord record, OaApprovalFlow flow) {
        List<OaApprovalNode> nodes = nodeMapper.selectByFlowId(flow.getId());
        if (nodes.isEmpty()) {
            // 没有节点，直接通过
            record.setStatus(2);
            recordMapper.updateById(record);
            return;
        }

        OaApprovalNode firstNode = nodes.get(0);
        record.setCurrentNode(1);
        recordMapper.updateById(record);

        // 处理第一个节点
        handleNextNode(record, firstNode, nodes, 0);
    }

    /**
     * 处理下一个节点
     */
    private void handleNextNode(OaApprovalRecord record, OaApprovalNode node, List<OaApprovalNode> nodes, int nodeIndex) {
        Integer nodeType = node.getNodeType();

        if (nodeType == null || nodeType == 1) {
            // 普通审批节点
            createNodeTasks(record, node);
        } else if (nodeType == 2) {
            // 抄送节点
            createNodeTasks(record, node);
            // 抄送节点创建后，立即流转到下一节点
            if (nodeIndex < nodes.size() - 1) {
                OaApprovalNode nextNode = nodes.get(nodeIndex + 1);
                record.setCurrentNode(nodeIndex + 2);
                recordMapper.updateById(record);
                handleNextNode(record, nextNode, nodes, nodeIndex + 1);
            } else {
                record.setStatus(2);
                recordMapper.updateById(record);
            }
        } else if (nodeType == 3) {
            // 条件分支节点
            handleConditionBranch(record, node, nodes, nodeIndex);
        } else if (nodeType == 4) {
            // 并行网关节点
            handleParallelBranch(record, node, nodes, nodeIndex);
        }
    }

    /**
     * 创建节点任务
     */
    private void createNodeTasks(OaApprovalRecord record, OaApprovalNode node) {
        List<Long> approverIds = getApproverIds(record, node);

        // 如果节点类型是条件分支或并行网关，审批人可以为空
        if (approverIds.isEmpty() && node.getNodeType() != 3 && node.getNodeType() != 4) {
            return;
        }

        for (Long approverId : approverIds) {
            SysUser approver = userMapper.selectById(approverId);
            if (approver == null) continue;

            OaApprovalTask task = new OaApprovalTask();
            task.setRecordId(record.getId());
            task.setNodeId(node.getId());
            task.setNodeName(node.getNodeName());
            task.setUserId(approverId);
            task.setUserName(approver.getRealName());
            task.setTaskType(node.getNodeType() == 2 ? 2 : 1);
            task.setTaskStatus(0);
            taskMapper.insert(task);
        }
    }

    /**
     * 处理条件分支
     */
    private void handleConditionBranch(OaApprovalRecord record, OaApprovalNode conditionNode, List<OaApprovalNode> nodes, int nodeIndex) {
        String conditionExpr = conditionNode.getConditionExpr();
        OaApprovalNode targetNode = null;

        if (conditionExpr != null && !conditionExpr.isEmpty()) {
            try {
                String[] branches = conditionExpr.split(";");
                for (String branch : branches) {
                    String[] parts = branch.split(":");
                    if (parts.length == 2) {
                        String branchNodeId = parts[0];
                        String expression = parts[1];

                        if (evaluateCondition(expression, record)) {
                            for (OaApprovalNode n : nodes) {
                                if (n.getId().toString().equals(branchNodeId)) {
                                    targetNode = n;
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                if (nodeIndex < nodes.size() - 1) {
                    targetNode = nodes.get(nodeIndex + 1);
                }
            }
        }

        if (targetNode != null) {
            int targetIndex = nodes.indexOf(targetNode);
            record.setCurrentNode(targetIndex + 1);
            recordMapper.updateById(record);
            createNodeTasks(record, targetNode);
        } else {
            record.setStatus(2);
            recordMapper.updateById(record);
        }
    }

    /**
     * 处理并行网关
     */
    private void handleParallelBranch(OaApprovalRecord record, OaApprovalNode parallelNode, List<OaApprovalNode> nodes, int nodeIndex) {
        List<OaApprovalNode> parallelBranches = new ArrayList<>();

        for (int i = nodeIndex + 1; i < nodes.size(); i++) {
            OaApprovalNode n = nodes.get(i);
            if (n.getNodeType() == 4 && n.getJoinType() != null && n.getJoinType() == 1) {
                break;
            }
            parallelBranches.add(n);
        }

        if (parallelBranches.isEmpty()) {
            record.setStatus(2);
            recordMapper.updateById(record);
            return;
        }

        for (OaApprovalNode branchNode : parallelBranches) {
            createNodeTasks(record, branchNode);
        }
    }

    /**
     * 评估条件表达式
     */
    private boolean evaluateCondition(String expression, OaApprovalRecord record) {
        if (expression == null || expression.isEmpty()) {
            return false;
        }

        try {
            Map<String, Object> formData = new HashMap<>();
            if (record.getFormData() != null && !record.getFormData().isEmpty()) {
                formData = com.alibaba.fastjson2.JSON.parseObject(record.getFormData(), Map.class);
            }

            expression = expression.trim();
            String[] operators = { ">=", "<=", "!=", ">", "<", "=" };
            for (String op : operators) {
                if (expression.contains(op)) {
                    String[] parts = expression.split(op);
                    if (parts.length == 2) {
                        String varName = parts[0].trim();
                        String valueStr = parts[1].trim();

                        Object varValue = formData.get(varName);
                        if (varValue == null) {
                            if ("amount".equals(varName)) {
                                varValue = 0;
                            } else if ("duration".equals(varName)) {
                                varValue = 0;
                            } else if ("deptId".equals(varName)) {
                                varValue = record.getDeptId();
                            }
                        }

                        double numValue = 0;
                        double targetValue = Double.parseDouble(valueStr);

                        if (varValue instanceof Number) {
                            numValue = ((Number) varValue).doubleValue();
                        } else if (varValue != null) {
                            try {
                                numValue = Double.parseDouble(varValue.toString());
                            } catch (NumberFormatException e) {
                                return false;
                            }
                        }

                        switch (op) {
                            case ">": return numValue > targetValue;
                            case "<": return numValue < targetValue;
                            case ">=": return numValue >= targetValue;
                            case "<=": return numValue <= targetValue;
                            case "=": return numValue == targetValue;
                            case "!=": return numValue != targetValue;
                        }
                    }
                    break;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /**
     * 获取审批人ID列表
     */
    private List<Long> getApproverIds(OaApprovalRecord record, OaApprovalNode node) {
        List<Long> ids = new ArrayList<>();

        if (node.getApproverType() == 1) {
            // 指定人员
            if (node.getApproverIds() != null && !node.getApproverIds().isEmpty()) {
                ids = com.alibaba.fastjson2.JSON.parseArray(node.getApproverIds(), Long.class);
            }
        } else if (node.getApproverType() == 2) {
            // 部门负责人
            if (record.getDeptId() != null) {
                SysDepartment dept = deptMapper.selectById(record.getDeptId());
                if (dept != null && dept.getLeaderId() != null) {
                    ids.add(dept.getLeaderId());
                }
            }
        }

        return ids;
    }

    @Override public void updateApply(ExpenseApplyDTO dto, Long userId) {
        OaExpenseApply apply = getById(dto.getId());
        if (apply == null || !apply.getApplicantId().equals(userId)) throw new BusinessException("申请不存在或无权修改");
        if (apply.getStatus() != 0 && apply.getStatus() != 5) throw new BusinessException("只能修改草稿或已退回的申请");
        apply.setExpenseType(dto.getExpenseType()); apply.setAmount(dto.getAmount()); apply.setReason(dto.getReason());
        if (dto.getAttachments() != null) apply.setAttachments(com.alibaba.fastjson2.JSON.toJSONString(dto.getAttachments()));
        updateById(apply);
    }
    @Override public void deleteApply(Long id, Long userId) {
        OaExpenseApply apply = getById(id);
        if (apply == null || !apply.getApplicantId().equals(userId)) throw new BusinessException("申请不存在或无权删除");
        if (apply.getStatus() != 0) throw new BusinessException("只能删除草稿状态的申请");
        removeById(id);
    }
    @Override public ExpenseApplyVO getDetail(Long id) {
        OaExpenseApply apply = getById(id);
        if (apply == null) throw new BusinessException("申请不存在");
        ExpenseApplyVO vo = new ExpenseApplyVO();
        vo.setId(apply.getId()); vo.setFlowId(apply.getFlowId()); vo.setExpenseType(apply.getExpenseType());
        vo.setExpenseTypeText(EXPENSE_TYPE_MAP.getOrDefault(apply.getExpenseType(), "未知"));
        vo.setAmount(apply.getAmount()); vo.setReason(apply.getReason()); vo.setAttachments(apply.getAttachments());
        vo.setStatus(apply.getStatus()); vo.setStatusText(STATUS_MAP.getOrDefault(apply.getStatus(), "未知"));
        vo.setApplicantId(apply.getApplicantId()); vo.setCreateTime(apply.getCreateTime()); vo.setUpdateTime(apply.getUpdateTime());
        SysUser user = userMapper.selectById(apply.getApplicantId());
        if (user != null) { vo.setApplicantName(user.getRealName());
            if (user.getDeptId() != null) { SysDepartment dept = deptMapper.selectById(user.getDeptId());
                if (dept != null) vo.setDeptName(dept.getDeptName()); } }
        OaApprovalRecord record = recordMapper.selectByBusiness("EXPENSE", id);
        if (record != null) vo.setRecordId(record.getId());
        return vo;
    }
}
