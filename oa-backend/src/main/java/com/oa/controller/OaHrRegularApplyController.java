package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.HrRegularApplyDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaHrRegularApplyService;
import com.oa.vo.HrRegularApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 转正申请控制器
 */
@RestController
@RequestMapping("/hr/regular")
public class OaHrRegularApplyController {

    @Autowired
    private OaHrRegularApplyService regularApplyService;

    /**
     * 分页查询转正申请列表
     */
    @GetMapping("/list")
    public Result<IPage<HrRegularApplyVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal LoginUser loginUser) {
        Page<HrRegularApplyVO> page = new Page<>(pageNum, pageSize);
        IPage<HrRegularApplyVO> result = regularApplyService.getPage(page, loginUser.getUserId(), status, keyword);
        return Result.success(result);
    }

    /**
     * 获取转正申请详情
     */
    @GetMapping("/{id}")
    public Result<HrRegularApplyVO> getDetail(@PathVariable Long id) {
        HrRegularApplyVO vo = regularApplyService.getDetail(id);
        return Result.success(vo);
    }

    /**
     * 提交转正申请
     */
    @PostMapping
    public Result<Long> submitApply(@Valid @RequestBody HrRegularApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        Long id = regularApplyService.submitApply(dto, loginUser.getUserId());
        return Result.success(id);
    }

    /**
     * 更新转正申请
     */
    @PutMapping
    public Result<Void> updateApply(@Valid @RequestBody HrRegularApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        regularApplyService.updateApply(dto, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 删除转正申请
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteApply(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        regularApplyService.deleteApply(id, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 领导评价
     */
    @PostMapping("/{id}/leaderEvaluate")
    public Result<Void> leaderEvaluate(
            @PathVariable Long id,
            @RequestParam String evaluation,
            @RequestParam Integer score,
            @RequestParam(required = false) String opinion,
            @AuthenticationPrincipal LoginUser loginUser) {
        regularApplyService.leaderEvaluate(id, loginUser.getUserId(), evaluation, score, opinion);
        return Result.success();
    }

    /**
     * 人事确认
     */
    @PostMapping("/{id}/hrConfirm")
    public Result<Void> hrConfirm(
            @PathVariable Long id,
            @RequestParam String opinion,
            @RequestParam Boolean approved,
            @AuthenticationPrincipal LoginUser loginUser) {
        regularApplyService.hrConfirm(id, loginUser.getUserId(), opinion, approved);
        return Result.success();
    }
}
