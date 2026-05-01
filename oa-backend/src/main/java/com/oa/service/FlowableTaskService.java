package com.oa.service;

import com.oa.dto.ApprovalActionDTO;
import com.oa.vo.FlowableTaskVO;
import org.flowable.task.api.Task;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

/**
 * Flowable任务服务
 */
public interface FlowableTaskService {

    /**
     * 获取待办任务列表
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param keyword 关键词
     * @return 任务列表
     */
    Page<FlowableTaskVO> getTodoTasks(Long userId, int pageNum, int pageSize, String keyword);

    /**
     * 获取已办任务列表
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param keyword 关键词
     * @return 任务列表
     */
    Page<FlowableTaskVO> getDoneTasks(Long userId, int pageNum, int pageSize, String keyword);

    /**
     * 获取我发起的流程列表
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param status 状态
     * @return 流程列表
     */
    Page<FlowableTaskVO> getMyProcesses(Long userId, int pageNum, int pageSize, Integer status);

    /**
     * 获取任务详情
     * @param taskId 任务ID
     * @return 任务详情
     */
    FlowableTaskVO getTaskDetail(String taskId);

    /**
     * 完成任务（同意）
     * @param taskId 任务ID
     * @param userId 用户ID
     * @param opinion 审批意见
     */
    void completeTask(String taskId, Long userId, String opinion);

    /**
     * 拒绝任务
     * @param taskId 任务ID
     * @param userId 用户ID
     * @param opinion 审批意见
     */
    void rejectTask(String taskId, Long userId, String opinion);

    /**
     * 退回任务
     * @param taskId 任务ID
     * @param userId 用户ID
     * @param targetNodeKey 目标节点Key
     * @param opinion 审批意见
     */
    void backTask(String taskId, Long userId, String targetNodeKey, String opinion);

    /**
     * 转交任务
     * @param taskId 任务ID
     * @param userId 当前用户ID
     * @param targetUserId 目标用户ID
     * @param opinion 说明
     */
    void delegateTask(String taskId, Long userId, Long targetUserId, String opinion);

    /**
     * 加签
     * @param taskId 任务ID
     * @param userId 当前用户ID
     * @param addUserIds 加签用户ID列表
     * @param opinion 说明
     */
    void addSigner(String taskId, Long userId, List<Long> addUserIds, String opinion);

    /**
     * 认领任务
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    void claimTask(String taskId, Long userId);

    /**
     * 取消认领任务
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    void unclaimTask(String taskId, Long userId);

    /**
     * 撤回流程
     * @param processInstanceId 流程实例ID
     * @param userId 用户ID
     */
    void withdrawProcess(String processInstanceId, Long userId);

    /**
     * 获取任务审批历史
     * @param processInstanceId 流程实例ID
     * @return 历史记录
     */
    List<Map<String, Object>> getTaskHistory(String processInstanceId);

    /**
     * 获取流程审批时间线
     * @param processInstanceId 流程实例ID
     * @return 时间线
     */
    List<Map<String, Object>> getApprovalTimeline(String processInstanceId);

    /**
     * 判断用户是否可以审批任务
     * @param taskId 任务ID
     * @param userId 用户ID
     * @return 是否可以审批
     */
    boolean canApprove(String taskId, Long userId);

    /**
     * 获取可执行的操作列表
     * @param taskId 任务ID
     * @return 操作列表
     */
    List<String> getAvailableActions(String taskId);
}
