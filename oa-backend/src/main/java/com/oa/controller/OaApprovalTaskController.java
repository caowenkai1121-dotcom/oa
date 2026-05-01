package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.ApprovalActionDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaApprovalTaskService;
import com.oa.utils.RequestUtils;
import com.oa.vo.ApprovalDetailVO;
import com.oa.vo.ApprovalTaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 审批任务控制器
 */
@RestController
@RequestMapping("/approval/task")
public class OaApprovalTaskController {

    @Autowired
    private OaApprovalTaskService taskService;

    /**
     * 获取待办列表
     */
    @GetMapping("/todo")
    public Result<IPage<ApprovalTaskVO>> todoList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<ApprovalTaskVO> page = new Page<>(pageNum, pageSize);
        return Result.success(taskService.getTodoList(page, user.getUserId(), keyword));
    }

    /**
     * 获取已办列表
     */
    @GetMapping("/done")
    public Result<IPage<ApprovalTaskVO>> doneList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<ApprovalTaskVO> page = new Page<>(pageNum, pageSize);
        return Result.success(taskService.getDoneList(page, user.getUserId(), keyword));
    }

    /**
     * 获取我发起的列表
     */
    @GetMapping("/mine")
    public Result<IPage<ApprovalTaskVO>> mineList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<ApprovalTaskVO> page = new Page<>(pageNum, pageSize);
        return Result.success(taskService.getMineList(page, user.getUserId(), keyword, status));
    }

    /**
     * 获取抄送我的列表
     */
    @GetMapping("/cc")
    public Result<IPage<ApprovalTaskVO>> ccList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<ApprovalTaskVO> page = new Page<>(pageNum, pageSize);
        return Result.success(taskService.getCcList(page, user.getUserId()));
    }

    /**
     * 获取审批详情
     */
    @GetMapping("/detail/{recordId}")
    public Result<ApprovalDetailVO> detail(@PathVariable Long recordId) {
        LoginUser user = RequestUtils.getLoginUser();
        return Result.success(taskService.getDetail(recordId, user.getUserId()));
    }

    /**
     * 执行审批操作
     */
    @PostMapping("/action")
    public Result<Void> action(@RequestBody @Validated ApprovalActionDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        taskService.executeAction(dto, user.getUserId());
        return Result.success();
    }

    /**
     * 撤回申请
     */
    @PostMapping("/withdraw/{recordId}")
    public Result<Void> withdraw(@PathVariable Long recordId) {
        LoginUser user = RequestUtils.getLoginUser();
        taskService.withdraw(recordId, user.getUserId());
        return Result.success();
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{taskId}")
    public Result<ApprovalTaskVO> taskDetail(@PathVariable Long taskId) {
        return Result.success(taskService.getTaskDetail(taskId));
    }
}
