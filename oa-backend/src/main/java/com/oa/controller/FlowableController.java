package com.oa.controller;

import com.oa.common.Result;
import com.oa.dto.ProcessModelDTO;
import com.oa.service.FlowableProcessService;
import com.oa.service.FlowableTaskService;
import com.oa.vo.FlowableTaskVO;
import com.oa.vo.ProcessDefinitionVO;
import com.oa.vo.ProcessInstanceVO;
import com.oa.security.LoginUser;
import com.oa.utils.RequestUtils;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Flowable工作流控制器
 */
@RestController
@RequestMapping("/flowable")
public class FlowableController {

    @Autowired
    private FlowableProcessService processService;

    @Autowired
    private FlowableTaskService taskService;

    // ==================== 流程定义相关 ====================

    /**
     * 部署流程定义
     */
    @PostMapping("/process/deploy")
    public Result<Map<String, Object>> deployProcess(@RequestBody ProcessModelDTO dto) {
        Deployment deployment = processService.deployProcess(dto.getName(), dto.getBpmnXml());
        Map<String, Object> result = new HashMap<>();
        result.put("deploymentId", deployment.getId());
        result.put("name", deployment.getName());
        return Result.success(result);
    }

    /**
     * 通过文件部署流程定义
     */
    @PostMapping("/process/deploy/file")
    public Result<Map<String, Object>> deployProcessByFile(
            @RequestParam String name,
            @RequestParam MultipartFile file) {
        Deployment deployment = processService.deployProcessByFile(name, file);
        Map<String, Object> result = new HashMap<>();
        result.put("deploymentId", deployment.getId());
        result.put("name", deployment.getName());
        return Result.success(result);
    }

    /**
     * 获取流程定义列表
     */
    @GetMapping("/process/definition/list")
    public Result<List<ProcessDefinitionVO>> getProcessDefinitionList(
            @RequestParam(required = false) String keyword) {
        return Result.success(processService.getProcessDefinitionList(keyword));
    }

    /**
     * 获取流程定义XML
     */
    @GetMapping("/process/definition/xml/{processDefinitionId}")
    public Result<String> getProcessDefinitionXml(@PathVariable String processDefinitionId) {
        return Result.success(processService.getProcessDefinitionXml(processDefinitionId));
    }

    /**
     * 删除流程定义
     */
    @DeleteMapping("/process/definition/{deploymentId}")
    public Result<Void> deleteDeployment(
            @PathVariable String deploymentId,
            @RequestParam(defaultValue = "false") boolean cascade) {
        processService.deleteDeployment(deploymentId, cascade);
        return Result.success();
    }

    /**
     * 挂起流程定义
     */
    @PutMapping("/process/definition/suspend/{processDefinitionId}")
    public Result<Void> suspendProcessDefinition(@PathVariable String processDefinitionId) {
        processService.suspendProcessDefinition(processDefinitionId);
        return Result.success();
    }

    /**
     * 激活流程定义
     */
    @PutMapping("/process/definition/activate/{processDefinitionId}")
    public Result<Void> activateProcessDefinition(@PathVariable String processDefinitionId) {
        processService.activateProcessDefinition(processDefinitionId);
        return Result.success();
    }

    // ==================== 流程实例相关 ====================

    /**
     * 启动流程实例
     */
    @PostMapping("/process/start")
    public Result<Map<String, Object>> startProcess(@RequestBody Map<String, Object> params) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        String processDefinitionKey = (String) params.get("processDefinitionKey");
        String businessKey = (String) params.get("businessKey");
        @SuppressWarnings("unchecked")
        Map<String, Object> variables = (Map<String, Object>) params.get("variables");

        // 添加发起人信息
        if (variables == null) {
            variables = new HashMap<>();
        }
        variables.put("startUserId", loginUser.getUserId());
        variables.put("startUserName", loginUser.getRealName());

        ProcessInstance instance = processService.startProcess(processDefinitionKey, businessKey, variables);

        Map<String, Object> result = new HashMap<>();
        result.put("processInstanceId", instance.getId());
        result.put("processDefinitionId", instance.getProcessDefinitionId());
        result.put("businessKey", instance.getBusinessKey());
        return Result.success(result);
    }

    /**
     * 获取流程实例列表
     */
    @GetMapping("/process/instance/list")
    public Result<List<ProcessInstanceVO>> getProcessInstanceList(
            @RequestParam(required = false) String businessType) {
        return Result.success(processService.getProcessInstanceList(businessType));
    }

    /**
     * 删除流程实例
     */
    @DeleteMapping("/process/instance/{processInstanceId}")
    public Result<Void> deleteProcessInstance(
            @PathVariable String processInstanceId,
            @RequestParam(required = false) String deleteReason) {
        processService.deleteProcessInstance(processInstanceId, deleteReason);
        return Result.success();
    }

    /**
     * 获取流程图
     */
    @GetMapping("/process/diagram/{processInstanceId}")
    public ResponseEntity<byte[]> getProcessDiagram(@PathVariable String processInstanceId) {
        byte[] diagram = processService.getProcessDiagram(processInstanceId);
        if (diagram == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=process-diagram.png")
                .contentType(MediaType.IMAGE_PNG)
                .body(diagram);
    }

    // ==================== 任务相关 ====================

    /**
     * 获取待办任务
     */
    @GetMapping("/task/todo")
    public Result<Page<FlowableTaskVO>> getTodoTasks(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        return Result.success(taskService.getTodoTasks(loginUser.getUserId(), pageNum, pageSize, keyword));
    }

    /**
     * 获取已办任务
     */
    @GetMapping("/task/done")
    public Result<Page<FlowableTaskVO>> getDoneTasks(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        return Result.success(taskService.getDoneTasks(loginUser.getUserId(), pageNum, pageSize, keyword));
    }

    /**
     * 获取我发起的流程
     */
    @GetMapping("/task/mine")
    public Result<Page<FlowableTaskVO>> getMyProcesses(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        return Result.success(taskService.getMyProcesses(loginUser.getUserId(), pageNum, pageSize, status));
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/task/detail/{taskId}")
    public Result<FlowableTaskVO> getTaskDetail(@PathVariable String taskId) {
        return Result.success(taskService.getTaskDetail(taskId));
    }

    /**
     * 完成任务（同意）
     */
    @PostMapping("/task/complete/{taskId}")
    public Result<Void> completeTask(
            @PathVariable String taskId,
            @RequestParam(required = false) String opinion) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.completeTask(taskId, loginUser.getUserId(), opinion);
        return Result.success();
    }

    /**
     * 拒绝任务
     */
    @PostMapping("/task/reject/{taskId}")
    public Result<Void> rejectTask(
            @PathVariable String taskId,
            @RequestParam(required = false) String opinion) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.rejectTask(taskId, loginUser.getUserId(), opinion);
        return Result.success();
    }

    /**
     * 退回任务
     */
    @PostMapping("/task/back/{taskId}")
    public Result<Void> backTask(
            @PathVariable String taskId,
            @RequestParam String targetNodeKey,
            @RequestParam(required = false) String opinion) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.backTask(taskId, loginUser.getUserId(), targetNodeKey, opinion);
        return Result.success();
    }

    /**
     * 转交任务
     */
    @PostMapping("/task/delegate/{taskId}")
    public Result<Void> delegateTask(
            @PathVariable String taskId,
            @RequestParam Long targetUserId,
            @RequestParam(required = false) String opinion) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.delegateTask(taskId, loginUser.getUserId(), targetUserId, opinion);
        return Result.success();
    }

    /**
     * 加签
     */
    @PostMapping("/task/addSigner/{taskId}")
    public Result<Void> addSigner(
            @PathVariable String taskId,
            @RequestBody List<Long> addUserIds,
            @RequestParam(required = false) String opinion) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.addSigner(taskId, loginUser.getUserId(), addUserIds, opinion);
        return Result.success();
    }

    /**
     * 认领任务
     */
    @PostMapping("/task/claim/{taskId}")
    public Result<Void> claimTask(@PathVariable String taskId) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.claimTask(taskId, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 取消认领
     */
    @PostMapping("/task/unclaim/{taskId}")
    public Result<Void> unclaimTask(@PathVariable String taskId) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.unclaimTask(taskId, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 撤回流程
     */
    @PostMapping("/task/withdraw/{processInstanceId}")
    public Result<Void> withdrawProcess(@PathVariable String processInstanceId) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        taskService.withdrawProcess(processInstanceId, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 获取任务审批历史
     */
    @GetMapping("/task/history/{processInstanceId}")
    public Result<List<Map<String, Object>>> getTaskHistory(@PathVariable String processInstanceId) {
        return Result.success(taskService.getTaskHistory(processInstanceId));
    }

    /**
     * 获取审批时间线
     */
    @GetMapping("/task/timeline/{processInstanceId}")
    public Result<List<Map<String, Object>>> getApprovalTimeline(@PathVariable String processInstanceId) {
        return Result.success(taskService.getApprovalTimeline(processInstanceId));
    }

    /**
     * 判断是否可审批
     */
    @GetMapping("/task/canApprove/{taskId}")
    public Result<Boolean> canApprove(@PathVariable String taskId) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        return Result.success(taskService.canApprove(taskId, loginUser.getUserId()));
    }

    /**
     * 获取可执行操作
     */
    @GetMapping("/task/actions/{taskId}")
    public Result<List<String>> getAvailableActions(@PathVariable String taskId) {
        return Result.success(taskService.getAvailableActions(taskId));
    }
}
