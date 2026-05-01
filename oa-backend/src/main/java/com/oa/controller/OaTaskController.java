package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.TaskDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaTaskService;
import com.oa.utils.RequestUtils;
import com.oa.vo.TaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 任务控制器
 */
@RestController
@RequestMapping("/task")
public class OaTaskController {

    @Autowired
    private OaTaskService taskService;

    /**
     * 创建任务
     */
    @PostMapping
    public Result<TaskVO> create(@Valid @RequestBody TaskDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        TaskVO vo = taskService.create(user.getUserId(), dto);
        return Result.success("创建成功", vo);
    }

    /**
     * 更新任务
     */
    @PutMapping
    public Result<TaskVO> update(@Valid @RequestBody TaskDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        TaskVO vo = taskService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除任务
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        taskService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{id}")
    public Result<TaskVO> getById(@PathVariable Long id) {
        TaskVO vo = taskService.getById(id);
        return Result.success(vo);
    }

    /**
     * 获取我创建的任务
     */
    @GetMapping("/created")
    public Result<Page<TaskVO>> getMyCreated(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<TaskVO> page = taskService.getMyCreated(user.getUserId(), pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 获取我负责的任务
     */
    @GetMapping("/assigned")
    public Result<Page<TaskVO>> getMyAssigned(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<TaskVO> page = taskService.getMyAssigned(user.getUserId(), pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 获取我参与的任务
     */
    @GetMapping("/participated")
    public Result<Page<TaskVO>> getMyParticipated(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<TaskVO> page = taskService.getMyParticipated(user.getUserId(), pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 更新任务状态
     */
    @PutMapping("/status/{id}")
    public Result<TaskVO> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        TaskVO vo = taskService.updateStatus(user.getUserId(), id, status);
        return Result.success("状态更新成功", vo);
    }

    /**
     * 更新任务进度
     */
    @PutMapping("/progress/{id}")
    public Result<TaskVO> updateProgress(@PathVariable Long id, @RequestParam Integer progress) {
        LoginUser user = RequestUtils.getLoginUser();
        TaskVO vo = taskService.updateProgress(user.getUserId(), id, progress);
        return Result.success("进度更新成功", vo);
    }
}
