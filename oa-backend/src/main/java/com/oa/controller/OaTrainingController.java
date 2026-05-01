package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.TrainingDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaTrainingService;
import com.oa.utils.RequestUtils;
import com.oa.vo.TrainingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 培训控制器
 */
@RestController
@RequestMapping("/training")
public class OaTrainingController {

    @Autowired
    private OaTrainingService trainingService;

    /**
     * 创建培训
     */
    @PostMapping
    public Result<TrainingVO> create(@Valid @RequestBody TrainingDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        TrainingVO vo = trainingService.create(user.getUserId(), dto);
        return Result.success("创建成功", vo);
    }

    /**
     * 更新培训
     */
    @PutMapping
    public Result<TrainingVO> update(@Valid @RequestBody TrainingDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        TrainingVO vo = trainingService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除培训
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        trainingService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取培训详情
     */
    @GetMapping("/{id}")
    public Result<TrainingVO> getById(@PathVariable Long id) {
        TrainingVO vo = trainingService.getById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询培训列表
     */
    @GetMapping("/page")
    public Result<Page<TrainingVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<TrainingVO> page = trainingService.getPage(pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 获取我参与的培训
     */
    @GetMapping("/my")
    public Result<Page<TrainingVO>> getMyTraining(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<TrainingVO> page = trainingService.getMyTraining(user.getUserId(), pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 签到
     */
    @PostMapping("/sign/{trainingId}")
    public Result<?> sign(@PathVariable Long trainingId) {
        LoginUser user = RequestUtils.getLoginUser();
        trainingService.sign(user.getUserId(), trainingId);
        return Result.success("签到成功");
    }

    /**
     * 更新培训状态
     */
    @PutMapping("/status/{id}")
    public Result<TrainingVO> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        TrainingVO vo = trainingService.updateStatus(user.getUserId(), id, status);
        return Result.success("状态更新成功", vo);
    }
}
