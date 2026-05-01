package com.oa.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.ApprovalActionDTO;
import com.oa.entity.*;
import com.oa.exception.BusinessException;
import com.oa.mapper.*;
import com.oa.security.LoginUser;
import com.oa.service.OaApprovalTaskService;
import com.oa.utils.RequestUtils;
import com.oa.vo.ApprovalDetailVO;
import com.oa.vo.ApprovalTaskVO;
import com.oa.vo.ApprovalTimelineVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批任务服务实现
 * 核心审批流程引擎
 */
@Service
public class OaApprovalTaskServiceImpl implements OaApprovalTaskService {

    @Autowired
    private OaApprovalTaskMapper taskMapper;

    @Autowired
    private OaApprovalRecordMapper recordMapper;

    @Autowired
    private OaApprovalFlowMapper flowMapper;

    @Autowired
    private OaApprovalNodeMapper nodeMapper;

    @Autowired
    private OaApprovalLogMapper logMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysDepartmentMapper deptMapper;

    // 业务类型文本映射
    private static final Map<String, String> BUSINESS_TYPE_MAP = new HashMap<>();
    static {
        BUSINESS_TYPE_MAP.put("LEAVE", "请假");
        BUSINESS_TYPE_MAP.put("OVERTIME", "加班");
        BUSINESS_TYPE_MAP.put("TRAVEL", "出差");
        BUSINESS_TYPE_MAP.put("EXPENSE", "报销");
        BUSINESS_TYPE_MAP.put("PURCHASE", "采购");
    }

    // 状态文本映射
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();
    static {
        STATUS_MAP.put(0, "待提交");
        STATUS_MAP.put(1, "审批中");
        STATUS_MAP.put(2, "已通过");
        STATUS_MAP.put(3, "已拒绝");
        STATUS_MAP.put(4, "已撤回");
        STATUS_MAP.put(5, "已退回");
    }

    // 紧急程度映射
    private static final Map<Integer, String> URGENT_MAP = new HashMap<>();
    static {
        URGENT_MAP.put(1, "普通");
        URGENT_MAP.put(2, "紧急");
        URGENT_MAP.put(3, "非常紧急");
    }

    // 操作类型映射
    private static final Map<Integer, String> ACTION_MAP = new HashMap<>();
    static {
        ACTION_MAP.put(1, "同意");
        ACTION_MAP.put(2, "拒绝");
        ACTION_MAP.put(3, "退回");
        ACTION_MAP.put(4, "转交");
        ACTION_MAP.put(5, "加签");
        ACTION_MAP.put(6, "评论");
        ACTION_MAP.put(7, "提交");
        ACTION_MAP.put(8, "撤回");
    }

    // 节点模式映射
    private static final Map<Integer, String> NODE_MODE_MAP = new HashMap<>();
    static {
        NODE_MODE_MAP.put(1, "单人审批");
        NODE_MODE_MAP.put(2, "会签");
        NODE_MODE_MAP.put(3, "或签");
        NODE_MODE_MAP.put(4, "依次审批");
        NODE_MODE_MAP.put(5, "抄送");
    }

    @Override
    public IPage<ApprovalTaskVO> getTodoList(Page<ApprovalTaskVO> page, Long userId, String keyword) {
        IPage<ApprovalTaskVO> result = taskMapper.selectTodoPage(page, userId);
        fillTaskVOList(result.getRecords());
        return result;
    }

    @Override
    public IPage<ApprovalTaskVO> getDoneList(Page<ApprovalTaskVO> page, Long userId, String keyword) {
        IPage<ApprovalTaskVO> result = taskMapper.selectDonePage(page, userId);
        fillTaskVOList(result.getRecords());
        return result;
    }

    @Override
    public IPage<ApprovalTaskVO> getMineList(Page<ApprovalTaskVO> page, Long userId, String keyword, Integer status) {
        // 查询我发起的申请
        LambdaQueryWrapper<OaApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaApprovalRecord::getApplicantId, userId);
        if (StringUtils.hasText(keyword)) {
            wrapper.like(OaApprovalRecord::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(OaApprovalRecord::getStatus, status);
        }
        wrapper.orderByDesc(OaApprovalRecord::getCreateTime);

        Page<OaApprovalRecord> recordPage = new Page<>(page.getCurrent(), page.getSize());
        recordMapper.selectPage(recordPage, wrapper);

        // 转换为VO
        Page<ApprovalTaskVO> result = new Page<>(page.getCurrent(), page.getSize(), recordPage.getTotal());
        List<ApprovalTaskVO> voList = recordPage.getRecords().stream().map(record -> {
            ApprovalTaskVO vo = new ApprovalTaskVO();
            vo.setRecordId(record.getId());
            vo.setBusinessType(record.getBusinessType());
            vo.setBusinessTypeText(BUSINESS_TYPE_MAP.getOrDefault(record.getBusinessType(), record.getBusinessType()));
            vo.setTitle(record.getTitle());
            vo.setContent(record.getContent());
            vo.setApplicantId(record.getApplicantId());
            vo.setApplicantName(record.getApplicantName());
            vo.setDeptName(record.getDeptName());
            vo.setUrgentLevel(record.getUrgentLevel());
            vo.setUrgentLevelText(URGENT_MAP.getOrDefault(record.getUrgentLevel(), "普通"));
            vo.setStatus(record.getStatus());
            vo.setStatusText(STATUS_MAP.getOrDefault(record.getStatus(), "未知"));
            vo.setFormData(record.getFormData());
            vo.setCreateTime(record.getCreateTime());
            vo.setSubmitTime(record.getSubmitTime());
            return vo;
        }).collect(Collectors.toList());

        fillCurrentApprovers(voList);
        result.setRecords(voList);
        return result;
    }

    @Override
    public IPage<ApprovalTaskVO> getCcList(Page<ApprovalTaskVO> page, Long userId) {
        // 查询抄送给我的任务
        IPage<ApprovalTaskVO> result = taskMapper.selectCcPage(page, userId);
        fillTaskVOList(result.getRecords());
        return result;
    }

    @Override
    public ApprovalDetailVO getDetail(Long recordId, Long userId) {
        OaApprovalRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }

        ApprovalDetailVO vo = new ApprovalDetailVO();
        vo.setId(record.getId());
        vo.setBusinessType(record.getBusinessType());
        vo.setBusinessTypeText(BUSINESS_TYPE_MAP.getOrDefault(record.getBusinessType(), record.getBusinessType()));
        vo.setBusinessId(record.getBusinessId());
        vo.setFlowId(record.getFlowId());
        vo.setFlowName(record.getFlowName());
        vo.setApplicantId(record.getApplicantId());
        vo.setApplicantName(record.getApplicantName());
        vo.setDeptName(record.getDeptName());
        vo.setTitle(record.getTitle());
        vo.setContent(record.getContent());
        vo.setUrgentLevel(record.getUrgentLevel());
        vo.setUrgentLevelText(URGENT_MAP.getOrDefault(record.getUrgentLevel(), "普通"));
        vo.setStatus(record.getStatus());
        vo.setStatusText(STATUS_MAP.getOrDefault(record.getStatus(), "未知"));
        vo.setFormData(record.getFormData());
        vo.setSubmitTime(record.getSubmitTime());
        vo.setCreateTime(record.getCreateTime());
        vo.setCurrentNode(record.getCurrentNode());

        // 获取流程时间线
        vo.setTimeline(buildTimeline(recordId));

        // 获取当前审批人
        List<OaApprovalTask> pendingTasks = taskMapper.selectPendingByRecordId(recordId);
        List<ApprovalDetailVO.ApproverInfo> approvers = pendingTasks.stream()
                .map(task -> {
                    ApprovalDetailVO.ApproverInfo info = new ApprovalDetailVO.ApproverInfo();
                    info.setUserId(task.getUserId());
                    info.setUserName(task.getUserName());
                    info.setTaskStatus(task.getTaskStatus());
                    info.setTaskStatusText(getTaskStatusText(task.getTaskStatus()));
                    return info;
                }).collect(Collectors.toList());
        vo.setCurrentApprovers(approvers);
        vo.setCurrentNodeNames(pendingTasks.stream()
                .map(OaApprovalTask::getNodeName)
                .distinct()
                .collect(Collectors.joining("、")));

        // 判断当前用户是否可操作
        OaApprovalTask userTask = taskMapper.selectUserPendingTask(recordId, userId);
        vo.setCanApprove(userTask != null);
        vo.setCurrentTaskId(userTask != null ? userTask.getId() : null);

        // 获取可执行的操作
        if (userTask != null) {
            vo.setAvailableActions(getAvailableActions(record, userTask));
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeAction(ApprovalActionDTO dto, Long userId) {
        // 获取任务
        OaApprovalTask task = taskMapper.selectById(dto.getTaskId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (task.getTaskStatus() != 0) {
            throw new BusinessException("该任务已处理");
        }
        if (!task.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此任务");
        }

        // 获取审批记录
        OaApprovalRecord record = recordMapper.selectById(task.getRecordId());
        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }
        if (record.getStatus() != 1) {
            throw new BusinessException("该申请不在审批中");
        }

        // 获取节点信息
        OaApprovalNode node = nodeMapper.selectById(task.getNodeId());

        // 记录日志
        OaApprovalLog log = new OaApprovalLog();
        log.setRecordId(record.getId());
        log.setNodeId(task.getNodeId());
        log.setNodeName(task.getNodeName());
        log.setOperatorId(userId);
        log.setOperatorName(task.getUserName());
        log.setAction(dto.getAction());
        log.setOpinion(dto.getOpinion());
        log.setAttachment(dto.getAttachment());

        // 处理不同的操作
        switch (dto.getAction()) {
            case 1: // 同意
                handleApprove(task, record, node, log);
                break;
            case 2: // 拒绝
                handleReject(task, record, log);
                break;
            case 3: // 退回
                handleBack(task, record, dto, log);
                break;
            case 4: // 转交
                handleDelegate(task, dto, log);
                break;
            case 5: // 加签
                handleAddSigner(task, dto, log);
                break;
            default:
                throw new BusinessException("不支持的操作类型");
        }

        logMapper.insert(log);
    }

    /**
     * 处理同意操作
     */
    private void handleApprove(OaApprovalTask task, OaApprovalRecord record, OaApprovalNode node, OaApprovalLog log) {
        // 更新任务状态
        task.setTaskStatus(1);
        task.setAction(1);
        task.setFinishTime(LocalDateTime.now());
        taskMapper.updateById(task);

        // 或签模式下，取消其他审批人的待处理任务
        if (node != null && node.getNodeMode() == 3) {
            cancelOtherPendingTasks(record.getId(), node.getId(), task.getId());
        }

        // 判断节点是否完成
        boolean nodeComplete = checkNodeComplete(record.getId(), node);

        if (nodeComplete) {
            // 流转到下一节点
            moveToNextNode(record, node);
        }
    }

    /**
     * 取消节点中其他待处理的任务（用于或签模式）
     */
    private void cancelOtherPendingTasks(Long recordId, Long nodeId, Long excludeTaskId) {
        List<OaApprovalTask> pendingTasks = taskMapper.selectPendingByNode(recordId, nodeId);
        for (OaApprovalTask pendingTask : pendingTasks) {
            if (!pendingTask.getId().equals(excludeTaskId)) {
                pendingTask.setTaskStatus(3); // 已取消
                taskMapper.updateById(pendingTask);
            }
        }
    }

    /**
     * 检查节点是否完成
     */
    private boolean checkNodeComplete(Long recordId, OaApprovalNode node) {
        if (node == null) return true;

        // 获取节点所有待处理任务
        List<OaApprovalTask> pendingTasks = taskMapper.selectPendingByNode(recordId, node.getId());

        switch (node.getNodeMode()) {
            case 1: // 单人审批
                return pendingTasks.isEmpty();

            case 2: // 会签 - 所有人都同意
                return pendingTasks.isEmpty();

            case 3: // 或签 - 任意一人同意即可
                return true;

            case 4: // 依次审批
                // 检查当前审批人是否处理完
                return pendingTasks.isEmpty();

            case 5: // 抄送 - 直接完成
                return true;

            default:
                return pendingTasks.isEmpty();
        }
    }

    /**
     * 流转到下一节点
     */
    private void moveToNextNode(OaApprovalRecord record, OaApprovalNode currentNode) {
        // 获取流程的所有节点
        List<OaApprovalNode> nodes = nodeMapper.selectByFlowId(record.getFlowId());
        if (nodes.isEmpty()) {
            // 没有节点，直接通过
            record.setStatus(2);
            recordMapper.updateById(record);
            return;
        }

        // 找到当前节点的下一个节点
        int currentIndex = -1;
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getId().equals(currentNode.getId())) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1 || currentIndex >= nodes.size() - 1) {
            // 已经是最后一个节点，流程通过
            record.setStatus(2);
            recordMapper.updateById(record);
            return;
        }

        // 获取下一个节点
        OaApprovalNode nextNode = nodes.get(currentIndex + 1);
        record.setCurrentNode(currentIndex + 2);
        recordMapper.updateById(record);

        // 根据节点类型处理
        handleNextNode(record, nextNode, nodes, currentIndex + 1);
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
     * 处理条件分支
     */
    private void handleConditionBranch(OaApprovalRecord record, OaApprovalNode conditionNode, List<OaApprovalNode> nodes, int nodeIndex) {
        // 解析条件表达式
        String conditionExpr = conditionNode.getConditionExpr();
        OaApprovalNode targetNode = null;

        if (StringUtils.hasText(conditionExpr)) {
            try {
                // 解析条件表达式，格式：branchId1:condition1;branchId2:condition2
                // 例如：node_abc123:duration>3;node_xyz456:duration<=3
                String[] branches = conditionExpr.split(";");
                for (String branch : branches) {
                    String[] parts = branch.split(":");
                    if (parts.length == 2) {
                        String branchNodeId = parts[0].trim();
                        String expression = parts[1].trim();

                        // 评估条件表达式
                        if (evaluateCondition(expression, record)) {
                            // 找到目标分支节点 - 优先使用 nodeId 匹配，其次使用 id 匹配
                            for (OaApprovalNode n : nodes) {
                                // 先尝试用 nodeId（前端节点ID）匹配
                                if (n.getNodeId() != null && n.getNodeId().equals(branchNodeId)) {
                                    targetNode = n;
                                    break;
                                }
                                // 再尝试用数据库 id 匹配（兼容旧数据）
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
                // 条件解析失败，默认走第一个分支
                if (nodeIndex < nodes.size() - 1) {
                    targetNode = nodes.get(nodeIndex + 1);
                }
            }
        }

        if (targetNode != null) {
            // 更新当前节点
            int targetIndex = nodes.indexOf(targetNode);
            record.setCurrentNode(targetIndex + 1);
            recordMapper.updateById(record);

            // 创建目标节点的任务
            createNodeTasks(record, targetNode);
        } else {
            // 没有匹配的条件，流程结束
            record.setStatus(2);
            recordMapper.updateById(record);
        }
    }

    /**
     * 处理并行网关
     */
    private void handleParallelBranch(OaApprovalRecord record, OaApprovalNode parallelNode, List<OaApprovalNode> nodes, int nodeIndex) {
        // 并行网关需要创建多个分支的任务
        // 获取后续需要并行处理的节点
        List<OaApprovalNode> parallelBranches = new ArrayList<>();

        // 从当前并行节点开始，收集所有需要并行处理的节点
        // 直到遇到汇聚节点或流程结束
        for (int i = nodeIndex + 1; i < nodes.size(); i++) {
            OaApprovalNode n = nodes.get(i);
            // 检查是否是汇聚节点（通过joinType判断）
            if (n.getNodeType() == 4 && n.getJoinType() != null && n.getJoinType() == 1) {
                // 这是汇聚节点，停止收集
                break;
            }
            parallelBranches.add(n);
        }

        if (parallelBranches.isEmpty()) {
            // 没有并行分支，流程结束
            record.setStatus(2);
            recordMapper.updateById(record);
            return;
        }

        // 为每个并行分支创建任务
        for (OaApprovalNode branchNode : parallelBranches) {
            createNodeTasks(record, branchNode);
        }
    }

    /**
     * 评估条件表达式
     */
    private boolean evaluateCondition(String expression, OaApprovalRecord record) {
        if (!StringUtils.hasText(expression)) {
            return false;
        }

        try {
            // 解析表单数据
            Map<String, Object> formData = new HashMap<>();
            if (StringUtils.hasText(record.getFormData())) {
                formData = JSON.parseObject(record.getFormData(), Map.class);
            }

            // 简单的条件表达式解析
            // 支持：amount > 1000, amount <= 1000, duration >= 3 等格式
            expression = expression.trim();

            // 处理比较运算符
            String[] operators = { ">=", "<=", "!=", ">", "<", "=" };
            for (String op : operators) {
                if (expression.contains(op)) {
                    String[] parts = expression.split(op);
                    if (parts.length == 2) {
                        String varName = parts[0].trim();
                        String valueStr = parts[1].trim();

                        Object varValue = formData.get(varName);
                        if (varValue == null) {
                            // 尝试从记录中获取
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
                            case ">":
                                return numValue > targetValue;
                            case "<":
                                return numValue < targetValue;
                            case ">=":
                                return numValue >= targetValue;
                            case "<=":
                                return numValue <= targetValue;
                            case "=":
                            case "==":
                                return numValue == targetValue;
                            case "!=":
                                return numValue != targetValue;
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
     * 创建节点任务
     */
    private void createNodeTasks(OaApprovalRecord record, OaApprovalNode node) {
        List<Long> approverIds = getApproverIds(record, node);

        // 如果节点类型是条件分支或并行网关，审批人可以为空
        if (approverIds.isEmpty() && node.getNodeType() != 3 && node.getNodeType() != 4) {
            return;
        }

        int sort = 0;
        for (Long userId : approverIds) {
            SysUser user = userMapper.selectById(userId);
            if (user == null) continue;

            OaApprovalTask task = new OaApprovalTask();
            task.setRecordId(record.getId());
            task.setNodeId(node.getId());
            task.setNodeName(node.getNodeName());
            task.setUserId(userId);
            task.setUserName(user.getRealName());
            task.setTaskType(node.getNodeType() == 2 ? 2 : 1); // 抄送类型
            task.setTaskStatus(0);
            task.setSortOrder(sort++);
            taskMapper.insert(task);
        }
    }

    /**
     * 获取审批人ID列表
     */
    private List<Long> getApproverIds(OaApprovalRecord record, OaApprovalNode node) {
        List<Long> ids = new ArrayList<>();

        if (node.getApproverType() == 1) {
            // 指定人员
            if (StringUtils.hasText(node.getApproverIds())) {
                ids = JSON.parseArray(node.getApproverIds(), Long.class);
            }
        } else if (node.getApproverType() == 2) {
            // 部门负责人
            SysUser applicant = userMapper.selectById(record.getApplicantId());
            if (applicant != null && applicant.getDeptId() != null) {
                SysDepartment dept = deptMapper.selectById(applicant.getDeptId());
                if (dept != null && dept.getLeaderId() != null) {
                    ids.add(dept.getLeaderId());
                }
            }
        } else if (node.getApproverType() == 3) {
            // 角色 - 简化处理，取该角色的第一个用户
            // 实际项目中需要根据角色查询用户
            if (StringUtils.hasText(node.getApproverIds())) {
                ids = JSON.parseArray(node.getApproverIds(), Long.class);
            }
        }

        return ids;
    }

    /**
     * 处理拒绝操作
     */
    private void handleReject(OaApprovalTask task, OaApprovalRecord record, OaApprovalLog log) {
        // 更新任务状态
        task.setTaskStatus(1);
        task.setAction(2);
        task.setFinishTime(LocalDateTime.now());
        taskMapper.updateById(task);

        // 取消所有待处理任务
        taskMapper.cancelByRecordId(record.getId());

        // 更新记录状态
        record.setStatus(3);
        recordMapper.updateById(record);

        log.setToNodeId(0L); // 流程结束
    }

    /**
     * 处理退回操作
     */
    private void handleBack(OaApprovalTask task, OaApprovalRecord record, ApprovalActionDTO dto, OaApprovalLog log) {
        // 更新任务状态
        task.setTaskStatus(1);
        task.setAction(3);
        task.setFinishTime(LocalDateTime.now());
        taskMapper.updateById(task);

        // 取消所有待处理任务
        taskMapper.cancelByRecordId(record.getId());

        if (dto.getBackNodeId() != null) {
            // 退回到指定节点
            OaApprovalNode backNode = nodeMapper.selectById(dto.getBackNodeId());
            if (backNode != null) {
                record.setStatus(5);
                record.setCurrentNode(getNodeSort(record.getFlowId(), backNode.getId()));
                recordMapper.updateById(record);
                createNodeTasks(record, backNode);
            }
        } else {
            // 退回到发起人
            record.setStatus(5);
            record.setCurrentNode(0);
            recordMapper.updateById(record);
        }

        log.setAction(3);
    }

    /**
     * 处理转交操作
     */
    private void handleDelegate(OaApprovalTask task, ApprovalActionDTO dto, OaApprovalLog log) {
        if (dto.getDelegateUserId() == null) {
            throw new BusinessException("请选择转交目标用户");
        }

        SysUser delegateUser = userMapper.selectById(dto.getDelegateUserId());
        if (delegateUser == null) {
            throw new BusinessException("目标用户不存在");
        }

        // 创建新任务给转交目标
        OaApprovalTask newTask = new OaApprovalTask();
        newTask.setRecordId(task.getRecordId());
        newTask.setNodeId(task.getNodeId());
        newTask.setNodeName(task.getNodeName());
        newTask.setUserId(dto.getDelegateUserId());
        newTask.setUserName(delegateUser.getRealName());
        newTask.setTaskType(task.getTaskType());
        newTask.setTaskStatus(0);
        newTask.setDelegateFromId(task.getUserId());
        newTask.setDelegateFromName(task.getUserName());
        taskMapper.insert(newTask);

        // 更新原任务状态
        task.setTaskStatus(2); // 已转交
        task.setAction(4);
        task.setFinishTime(LocalDateTime.now());
        taskMapper.updateById(task);

        log.setDelegateFromId(task.getUserId());
        log.setDelegateToId(dto.getDelegateUserId());
        log.setDelegateToName(delegateUser.getRealName());
    }

    /**
     * 处理加签操作
     */
    private void handleAddSigner(OaApprovalTask task, ApprovalActionDTO dto, OaApprovalLog log) {
        if (dto.getAddUserIds() == null || dto.getAddUserIds().isEmpty()) {
            throw new BusinessException("请选择加签用户");
        }

        for (Long userId : dto.getAddUserIds()) {
            SysUser user = userMapper.selectById(userId);
            if (user == null) continue;

            OaApprovalTask newTask = new OaApprovalTask();
            newTask.setRecordId(task.getRecordId());
            newTask.setNodeId(task.getNodeId());
            newTask.setNodeName(task.getNodeName());
            newTask.setUserId(userId);
            newTask.setUserName(user.getRealName());
            newTask.setTaskType(3); // 加签任务
            newTask.setTaskStatus(0);
            newTask.setDelegateFromId(task.getUserId());
            newTask.setDelegateFromName(task.getUserName());
            taskMapper.insert(newTask);
        }

        log.setExtraData(JSON.toJSONString(dto.getAddUserIds()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long recordId, Long userId) {
        OaApprovalRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("审批记录不存在");
        }
        if (!record.getApplicantId().equals(userId)) {
            throw new BusinessException("只能撤回自己发起的申请");
        }
        if (record.getStatus() != 1) {
            throw new BusinessException("只能撤回审批中的申请");
        }

        // 取消所有待处理任务
        taskMapper.cancelByRecordId(record.getId());

        // 更新记录状态
        record.setStatus(4);
        recordMapper.updateById(record);

        // 记录日志
        OaApprovalLog log = new OaApprovalLog();
        log.setRecordId(recordId);
        log.setOperatorId(userId);
        log.setOperatorName(record.getApplicantName());
        log.setAction(8); // 撤回
        logMapper.insert(log);
    }

    @Override
    public ApprovalTaskVO getTaskDetail(Long taskId) {
        OaApprovalTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        OaApprovalRecord record = recordMapper.selectById(task.getRecordId());
        ApprovalTaskVO vo = new ApprovalTaskVO();
        vo.setId(task.getId());
        vo.setRecordId(record.getId());
        vo.setNodeId(task.getNodeId());
        vo.setNodeName(task.getNodeName());
        vo.setTaskStatus(task.getTaskStatus());
        vo.setBusinessType(record.getBusinessType());
        vo.setBusinessTypeText(BUSINESS_TYPE_MAP.getOrDefault(record.getBusinessType(), record.getBusinessType()));
        vo.setTitle(record.getTitle());
        vo.setContent(record.getContent());
        vo.setApplicantId(record.getApplicantId());
        vo.setApplicantName(record.getApplicantName());
        vo.setDeptName(record.getDeptName());
        vo.setUrgentLevel(record.getUrgentLevel());
        vo.setUrgentLevelText(URGENT_MAP.getOrDefault(record.getUrgentLevel(), "普通"));
        vo.setStatus(record.getStatus());
        vo.setStatusText(STATUS_MAP.getOrDefault(record.getStatus(), "未知"));
        vo.setFormData(record.getFormData());
        vo.setCreateTime(record.getCreateTime());
        vo.setSubmitTime(record.getSubmitTime());

        return vo;
    }

    /**
     * 构建流程时间线
     */
    private List<ApprovalTimelineVO> buildTimeline(Long recordId) {
        List<ApprovalTimelineVO> timeline = new ArrayList<>();

        // 获取审批记录
        OaApprovalRecord record = recordMapper.selectById(recordId);
        if (record == null) return timeline;

        // 获取流程节点
        List<OaApprovalNode> nodes = nodeMapper.selectByFlowId(record.getFlowId());
        List<OaApprovalLog> logs = logMapper.selectByRecordId(recordId);
        List<OaApprovalTask> allTasks = taskMapper.selectPendingByRecordId(recordId);
        // 获取所有任务（包括已处理的）
        List<OaApprovalTask> processedTasks = new ArrayList<>();
        LambdaQueryWrapper<OaApprovalTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(OaApprovalTask::getRecordId, recordId);
        taskWrapper.orderByAsc(OaApprovalTask::getCreateTime);
        processedTasks.addAll(taskMapper.selectList(taskWrapper));

        for (OaApprovalNode node : nodes) {
            ApprovalTimelineVO vo = new ApprovalTimelineVO();
            vo.setNodeId(node.getId());
            vo.setNodeName(node.getNodeName());
            vo.setNodeMode(node.getNodeMode());
            vo.setNodeModeText(NODE_MODE_MAP.getOrDefault(node.getNodeMode(), "审批"));
            vo.setSort(node.getSort());

            // 获取该节点的所有任务
            List<OaApprovalTask> nodeTasks = processedTasks.stream()
                    .filter(t -> t.getNodeId().equals(node.getId()))
                    .collect(Collectors.toList());

            // 判断节点状态
            boolean hasPending = nodeTasks.stream().anyMatch(t -> t.getTaskStatus() == 0);
            boolean hasProcessed = nodeTasks.stream().anyMatch(t -> t.getTaskStatus() == 1);

            if (hasPending) {
                vo.setNodeStatus(1); // 处理中
            } else if (hasProcessed) {
                vo.setNodeStatus(2); // 已完成
            } else {
                vo.setNodeStatus(0); // 待处理
            }
            vo.setNodeStatusText(getNodeStatusText(vo.getNodeStatus()));

            // 构建审批人详情
            List<ApprovalTimelineVO.ApproverDetail> approvers = nodeTasks.stream()
                    .map(task -> {
                        ApprovalTimelineVO.ApproverDetail detail = new ApprovalTimelineVO.ApproverDetail();
                        detail.setUserId(task.getUserId());
                        detail.setUserName(task.getUserName());
                        detail.setTaskStatus(task.getTaskStatus());
                        detail.setTaskStatusText(getTaskStatusText(task.getTaskStatus()));
                        detail.setAction(task.getAction());
                        detail.setActionText(ACTION_MAP.getOrDefault(task.getAction(), ""));
                        detail.setOpinion(task.getOpinion());
                        detail.setFinishTime(task.getFinishTime());
                        detail.setDelegateFromId(task.getDelegateFromId());
                        detail.setDelegateFromName(task.getDelegateFromName());
                        return detail;
                    }).collect(Collectors.toList());
            vo.setApprovers(approvers);

            timeline.add(vo);
        }

        return timeline;
    }

    /**
     * 获取节点排序
     */
    private Integer getNodeSort(Long flowId, Long nodeId) {
        List<OaApprovalNode> nodes = nodeMapper.selectByFlowId(flowId);
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getId().equals(nodeId)) {
                return i + 1;
            }
        }
        return 1;
    }

    /**
     * 获取可执行操作列表
     */
    private List<Integer> getAvailableActions(OaApprovalRecord record, OaApprovalTask task) {
        List<Integer> actions = new ArrayList<>();
        actions.add(1); // 同意
        actions.add(2); // 拒绝
        actions.add(3); // 退回
        actions.add(4); // 转交
        actions.add(5); // 加签
        return actions;
    }

    /**
     * 填充任务VO列表
     */
    private void fillTaskVOList(List<ApprovalTaskVO> list) {
        for (ApprovalTaskVO vo : list) {
            vo.setBusinessTypeText(BUSINESS_TYPE_MAP.getOrDefault(vo.getBusinessType(), vo.getBusinessType()));
            vo.setUrgentLevelText(URGENT_MAP.getOrDefault(vo.getUrgentLevel(), "普通"));
            vo.setStatusText(STATUS_MAP.getOrDefault(vo.getStatus(), "未知"));
            // 设置当前节点名称
            vo.setCurrentNodeName(vo.getNodeName());
            // 待办任务都可以审批
            vo.setCanApprove(vo.getTaskStatus() != null && vo.getTaskStatus() == 0);
        }
        fillCurrentApprovers(list);
    }

    /**
     * 填充当前审批人
     */
    private void fillCurrentApprovers(List<ApprovalTaskVO> list) {
        for (ApprovalTaskVO vo : list) {
            List<OaApprovalTask> pendingTasks = taskMapper.selectPendingByRecordId(vo.getRecordId());
            List<ApprovalTaskVO.ApproverInfo> approvers = pendingTasks.stream()
                    .map(task -> {
                        ApprovalTaskVO.ApproverInfo info = new ApprovalTaskVO.ApproverInfo();
                        info.setUserId(task.getUserId());
                        info.setUserName(task.getUserName());
                        info.setTaskStatus(task.getTaskStatus());
                        return info;
                    }).collect(Collectors.toList());
            vo.setCurrentApprovers(approvers);
        }
    }

    private String getTaskStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待处理";
            case 1: return "已处理";
            case 2: return "已转交";
            case 3: return "已取消";
            default: return "";
        }
    }

    private String getNodeStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待处理";
            case 1: return "处理中";
            case 2: return "已完成";
            case 3: return "已跳过";
            default: return "";
        }
    }
}
