package com.oa.service.impl;

import com.oa.entity.SysUser;
import com.oa.mapper.SysUserMapper;
import com.oa.service.FlowableTaskService;
import com.oa.vo.FlowableTaskVO;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Flowable任务服务实现
 */
@Service
public class FlowableTaskServiceImpl implements FlowableTaskService {

    @Autowired
    private TaskService taskService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private SysUserMapper userMapper;

    // 业务类型映射
    private static final Map<String, String> BUSINESS_TYPE_MAP = new HashMap<>();
    static {
        BUSINESS_TYPE_MAP.put("LEAVE", "请假申请");
        BUSINESS_TYPE_MAP.put("OVERTIME", "加班申请");
        BUSINESS_TYPE_MAP.put("TRAVEL", "出差申请");
        BUSINESS_TYPE_MAP.put("EXPENSE", "报销申请");
        BUSINESS_TYPE_MAP.put("PURCHASE", "采购申请");
    }

    // 紧急程度映射
    private static final Map<Integer, String> URGENT_MAP = new HashMap<>();
    static {
        URGENT_MAP.put(1, "普通");
        URGENT_MAP.put(2, "紧急");
        URGENT_MAP.put(3, "非常紧急");
    }

    // 流程状态映射
    private static final Map<Integer, String> PROCESS_STATUS_MAP = new HashMap<>();
    static {
        PROCESS_STATUS_MAP.put(0, "待提交");
        PROCESS_STATUS_MAP.put(1, "审批中");
        PROCESS_STATUS_MAP.put(2, "已通过");
        PROCESS_STATUS_MAP.put(3, "已拒绝");
        PROCESS_STATUS_MAP.put(4, "已撤回");
    }

    @Override
    public Page<FlowableTaskVO> getTodoTasks(Long userId, int pageNum, int pageSize, String keyword) {
        // 查询待办任务
        List<Task> tasks = taskService.createTaskQuery()
                .taskCandidateOrAssigned(String.valueOf(userId))
                .orderByTaskCreateTime().desc()
                .listPage((pageNum - 1) * pageSize, pageSize);

        // 查询总数
        long total = taskService.createTaskQuery()
                .taskCandidateOrAssigned(String.valueOf(userId))
                .count();

        List<FlowableTaskVO> voList = tasks.stream()
                .map(task -> convertToTaskVO(task, userId))
                .filter(vo -> keyword == null || vo.getTitle().contains(keyword))
                .collect(Collectors.toList());

        return new PageImpl<>(voList, PageRequest.of(pageNum - 1, pageSize), total);
    }

    @Override
    public Page<FlowableTaskVO> getDoneTasks(Long userId, int pageNum, int pageSize, String keyword) {
        // 查询已办任务
        List<HistoricTaskInstance> historicTasks = historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(String.valueOf(userId))
                .finished()
                .orderByHistoricTaskInstanceEndTime().desc()
                .listPage((pageNum - 1) * pageSize, pageSize);

        long total = historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(String.valueOf(userId))
                .finished()
                .count();

        List<FlowableTaskVO> voList = historicTasks.stream()
                .map(this::convertHistoricTaskToVO)
                .filter(vo -> keyword == null || vo.getTitle().contains(keyword))
                .collect(Collectors.toList());

        return new PageImpl<>(voList, PageRequest.of(pageNum - 1, pageSize), total);
    }

    @Override
    public Page<FlowableTaskVO> getMyProcesses(Long userId, int pageNum, int pageSize, Integer status) {
        // 查询我发起的流程
        List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                .variableValueEquals("startUserId", userId)
                .orderByProcessInstanceStartTime().desc()
                .listPage((pageNum - 1) * pageSize, pageSize);

        long total = historyService.createHistoricProcessInstanceQuery()
                .variableValueEquals("startUserId", userId)
                .count();

        List<FlowableTaskVO> voList = instances.stream()
                .map(this::convertProcessInstanceToVO)
                .collect(Collectors.toList());

        return new PageImpl<>(voList, PageRequest.of(pageNum - 1, pageSize), total);
    }

    @Override
    public FlowableTaskVO getTaskDetail(String taskId) {
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task != null) {
            return convertToTaskVO(task, null);
        }

        // 查询历史任务
        HistoricTaskInstance historicTask = historyService.createHistoricTaskInstanceQuery()
                .taskId(taskId)
                .singleResult();

        if (historicTask != null) {
            return convertHistoricTaskToVO(historicTask);
        }

        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(String taskId, Long userId, String opinion) {
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 设置审批意见
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", true);
        variables.put("approverId", userId);
        variables.put("approveTime", new Date());
        if (opinion != null) {
            variables.put("opinion_" + taskId, opinion);
        }

        // 完成任务
        taskService.complete(taskId, variables);

        // 添加审批记录
        addApprovalRecord(task.getProcessInstanceId(), taskId, userId, "同意", opinion, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectTask(String taskId, Long userId, String opinion) {
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 设置拒绝标记
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", false);
        variables.put("approverId", userId);
        variables.put("approveTime", new Date());
        if (opinion != null) {
            variables.put("opinion_" + taskId, opinion);
        }

        // 完成任务
        taskService.complete(taskId, variables);

        // 添加审批记录
        addApprovalRecord(task.getProcessInstanceId(), taskId, userId, "拒绝", opinion, 2);

        // 终止流程
        runtimeService.deleteProcessInstance(task.getProcessInstanceId(), "审批拒绝: " + opinion);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void backTask(String taskId, Long userId, String targetNodeKey, String opinion) {
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 退回到指定节点
        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(task.getProcessInstanceId())
                .moveActivityIdTo(task.getTaskDefinitionKey(), targetNodeKey)
                .changeState();

        // 添加审批记录
        addApprovalRecord(task.getProcessInstanceId(), taskId, userId, "退回", opinion, 3);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delegateTask(String taskId, Long userId, Long targetUserId, String opinion) {
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 获取目标用户信息
        SysUser targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new RuntimeException("目标用户不存在");
        }

        // 转交任务
        taskService.setOwner(taskId, String.valueOf(userId));
        taskService.setAssignee(taskId, String.valueOf(targetUserId));

        // 添加审批记录
        addApprovalRecord(task.getProcessInstanceId(), taskId, userId,
                "转交给" + targetUser.getRealName(), opinion, 4);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSigner(String taskId, Long userId, List<Long> addUserIds, String opinion) {
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 获取用户姓名列表
        List<String> names = new ArrayList<>();
        for (Long addUserId : addUserIds) {
            SysUser user = userMapper.selectById(addUserId);
            if (user != null) {
                names.add(user.getRealName());
                // 创建加签任务
                taskService.addCandidateUser(taskId, String.valueOf(addUserId));
            }
        }

        // 添加审批记录
        addApprovalRecord(task.getProcessInstanceId(), taskId, userId,
                "加签给" + String.join("、", names), opinion, 5);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimTask(String taskId, Long userId) {
        taskService.claim(taskId, String.valueOf(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unclaimTask(String taskId, Long userId) {
        taskService.unclaim(taskId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawProcess(String processInstanceId, Long userId) {
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (processInstance == null) {
            throw new RuntimeException("流程实例不存在或已结束");
        }

        // 检查是否是发起人
        Object startUserId = runtimeService.getVariable(processInstanceId, "startUserId");
        if (startUserId == null || !startUserId.equals(userId)) {
            throw new RuntimeException("只有发起人可以撤回");
        }

        // 删除流程实例
        runtimeService.deleteProcessInstance(processInstanceId, "发起人撤回");
    }

    @Override
    public List<Map<String, Object>> getTaskHistory(String processInstanceId) {
        List<HistoricTaskInstance> historicTasks = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricTaskInstanceStartTime().asc()
                .list();

        return historicTasks.stream().map(task -> {
            Map<String, Object> map = new HashMap<>();
            map.put("taskId", task.getId());
            map.put("taskName", task.getName());
            map.put("assignee", task.getAssignee());
            map.put("startTime", task.getStartTime());
            map.put("endTime", task.getEndTime());
            map.put("durationInMillis", task.getDurationInMillis());
            map.put("deleteReason", task.getDeleteReason());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getApprovalTimeline(String processInstanceId) {
        List<HistoricActivityInstance> activities = historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricActivityInstanceStartTime().asc()
                .list();

        return activities.stream().map(activity -> {
            Map<String, Object> map = new HashMap<>();
            map.put("activityId", activity.getActivityId());
            map.put("activityName", activity.getActivityName());
            map.put("activityType", activity.getActivityType());
            map.put("assignee", activity.getAssignee());
            map.put("startTime", activity.getStartTime());
            map.put("endTime", activity.getEndTime());
            map.put("durationInMillis", activity.getDurationInMillis());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public boolean canApprove(String taskId, Long userId) {
        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            return false;
        }

        // 检查是否是任务的候选人或负责人
        return String.valueOf(userId).equals(task.getAssignee()) ||
                taskService.createTaskQuery()
                        .taskId(taskId)
                        .taskCandidateUser(String.valueOf(userId))
                        .count() > 0;
    }

    @Override
    public List<String> getAvailableActions(String taskId) {
        List<String> actions = new ArrayList<>();
        actions.add("approve");    // 同意
        actions.add("reject");     // 拒绝
        actions.add("back");       // 退回
        actions.add("delegate");   // 转交
        actions.add("addSigner");  // 加签
        return actions;
    }

    /**
     * 转换Task为VO
     */
    private FlowableTaskVO convertToTaskVO(Task task, Long currentUserId) {
        FlowableTaskVO vo = new FlowableTaskVO();
        vo.setId(task.getId());
        vo.setName(task.getName());
        vo.setProcessInstanceId(task.getProcessInstanceId());
        vo.setProcessDefinitionId(task.getProcessDefinitionId());
        vo.setCreateTime(task.getCreateTime());
        vo.setAssignee(task.getAssignee());
        vo.setTaskStatus(0);
        vo.setTaskStatusText("待办");

        // 获取流程变量
        Map<String, Object> variables = taskService.getVariables(task.getId());
        vo.setVariables(variables);

        // 设置业务信息
        if (variables.get("businessType") != null) {
            vo.setBusinessType(variables.get("businessType").toString());
            vo.setBusinessTypeText(BUSINESS_TYPE_MAP.getOrDefault(
                    variables.get("businessType").toString(),
                    variables.get("businessType").toString()));
        }
        if (variables.get("title") != null) {
            vo.setTitle(variables.get("title").toString());
        }
        if (variables.get("content") != null) {
            vo.setContent(variables.get("content").toString());
        }
        if (variables.get("startUserId") != null) {
            vo.setApplicantId(Long.valueOf(variables.get("startUserId").toString()));
        }
        if (variables.get("startUserName") != null) {
            vo.setApplicantName(variables.get("startUserName").toString());
        }
        if (variables.get("urgentLevel") != null) {
            vo.setUrgentLevel(Integer.valueOf(variables.get("urgentLevel").toString()));
            vo.setUrgentLevelText(URGENT_MAP.getOrDefault(vo.getUrgentLevel(), "普通"));
        }
        if (variables.get("deptName") != null) {
            vo.setDeptName(variables.get("deptName").toString());
        }
        if (variables.get("formData") != null) {
            vo.setFormData(variables.get("formData").toString());
        }

        // 获取流程定义信息
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId())
                .singleResult();
        if (processInstance != null) {
            vo.setProcessDefinitionName(processInstance.getProcessDefinitionName());
            vo.setProcessDefinitionKey(processInstance.getProcessDefinitionKey());
            vo.setBusinessKey(processInstance.getBusinessKey());
        }

        // 设置当前节点名称
        vo.setCurrentNodeName(task.getName());

        // 判断是否可审批
        if (currentUserId != null) {
            vo.setCanApprove(canApprove(task.getId(), currentUserId));
        }
        vo.setAvailableActions(getAvailableActions(task.getId()));

        // 流程状态
        vo.setProcessStatus(1);
        vo.setProcessStatusText("审批中");

        return vo;
    }

    /**
     * 转换历史任务为VO
     */
    private FlowableTaskVO convertHistoricTaskToVO(HistoricTaskInstance task) {
        FlowableTaskVO vo = new FlowableTaskVO();
        vo.setId(task.getId());
        vo.setName(task.getName());
        vo.setProcessInstanceId(task.getProcessInstanceId());
        vo.setProcessDefinitionId(task.getProcessDefinitionId());
        vo.setCreateTime(task.getStartTime());
        vo.setEndTime(task.getEndTime());
        vo.setAssignee(task.getAssignee());
        vo.setTaskStatus(1);
        vo.setTaskStatusText("已办");

        // 获取历史流程变量
        HistoricProcessInstance processInstance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId())
                .singleResult();

        if (processInstance != null) {
            vo.setProcessDefinitionName(processInstance.getProcessDefinitionName());
            vo.setProcessDefinitionKey(processInstance.getProcessDefinitionKey());

            Map<String, Object> variables = processInstance.getProcessVariables();
            if (variables != null) {
                vo.setVariables(variables);
                if (variables.get("businessType") != null) {
                    vo.setBusinessType(variables.get("businessType").toString());
                    vo.setBusinessTypeText(BUSINESS_TYPE_MAP.getOrDefault(
                            variables.get("businessType").toString(),
                            variables.get("businessType").toString()));
                }
                if (variables.get("title") != null) {
                    vo.setTitle(variables.get("title").toString());
                }
                if (variables.get("startUserId") != null) {
                    vo.setApplicantId(Long.valueOf(variables.get("startUserId").toString()));
                }
                if (variables.get("startUserName") != null) {
                    vo.setApplicantName(variables.get("startUserName").toString());
                }
            }
        }

        return vo;
    }

    /**
     * 转换流程实例为VO
     */
    private FlowableTaskVO convertProcessInstanceToVO(HistoricProcessInstance instance) {
        FlowableTaskVO vo = new FlowableTaskVO();
        vo.setProcessInstanceId(instance.getId());
        vo.setProcessDefinitionId(instance.getProcessDefinitionId());
        vo.setProcessDefinitionName(instance.getProcessDefinitionName());
        vo.setProcessDefinitionKey(instance.getProcessDefinitionKey());
        vo.setCreateTime(instance.getStartTime());
        vo.setEndTime(instance.getEndTime());

        Map<String, Object> variables = instance.getProcessVariables();
        if (variables != null) {
            vo.setVariables(variables);
            if (variables.get("businessType") != null) {
                vo.setBusinessType(variables.get("businessType").toString());
                vo.setBusinessTypeText(BUSINESS_TYPE_MAP.getOrDefault(
                        variables.get("businessType").toString(),
                        variables.get("businessType").toString()));
            }
            if (variables.get("title") != null) {
                vo.setTitle(variables.get("title").toString());
            }
            if (variables.get("startUserId") != null) {
                vo.setApplicantId(Long.valueOf(variables.get("startUserId").toString()));
            }
            if (variables.get("startUserName") != null) {
                vo.setApplicantName(variables.get("startUserName").toString());
            }
        }

        // 设置流程状态
        if (instance.getEndTime() != null) {
            if (instance.getDeleteReason() != null) {
                vo.setProcessStatus(3); // 已拒绝
                vo.setProcessStatusText("已拒绝");
            } else {
                vo.setProcessStatus(2); // 已通过
                vo.setProcessStatusText("已通过");
            }
        } else {
            vo.setProcessStatus(1); // 审批中
            vo.setProcessStatusText("审批中");
        }

        return vo;
    }

    /**
     * 添加审批记录
     */
    private void addApprovalRecord(String processInstanceId, String taskId, Long userId,
                                   String action, String opinion, Integer actionType) {
        // 可以在这里将审批记录保存到自定义表中
        // 暂时使用流程变量存储
        String recordKey = "approval_record_" + System.currentTimeMillis();
        Map<String, Object> record = new HashMap<>();
        record.put("taskId", taskId);
        record.put("userId", userId);
        record.put("action", action);
        record.put("opinion", opinion);
        record.put("actionType", actionType);
        record.put("time", new Date());

        runtimeService.setVariable(processInstanceId, recordKey, record);
    }
}
