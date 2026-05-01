package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.HrTransferApplyDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaHrTransferApplyService;
import com.oa.vo.HrTransferApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 调动申请控制器
 */
@RestController
@RequestMapping("/hr/transfer")
public class OaHrTransferApplyController {

    @Autowired
    private OaHrTransferApplyService transferApplyService;

    /**
     * 分页查询调动申请列表
     */
    @GetMapping("/list")
    public Result<IPage<HrTransferApplyVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal LoginUser loginUser) {
        Page<HrTransferApplyVO> page = new Page<>(pageNum, pageSize);
        IPage<HrTransferApplyVO> result = transferApplyService.getPage(page, loginUser.getUserId(), status, keyword);
        return Result.success(result);
    }

    /**
     * 获取调动申请详情
     */
    @GetMapping("/{id}")
    public Result<HrTransferApplyVO> getDetail(@PathVariable Long id) {
        HrTransferApplyVO vo = transferApplyService.getDetail(id);
        return Result.success(vo);
    }

    /**
     * 提交调动申请
     */
    @PostMapping
    public Result<Long> submitApply(@Valid @RequestBody HrTransferApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        Long id = transferApplyService.submitApply(dto, loginUser.getUserId());
        return Result.success(id);
    }

    /**
     * 更新调动申请
     */
    @PutMapping
    public Result<Void> updateApply(@Valid @RequestBody HrTransferApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        transferApplyService.updateApply(dto, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 删除调动申请
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteApply(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        transferApplyService.deleteApply(id, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 原部门审批
     */
    @PostMapping("/{id}/originalDeptApprove")
    public Result<Void> originalDeptApprove(
            @PathVariable Long id,
            @RequestParam String opinion,
            @RequestParam Boolean approved,
            @AuthenticationPrincipal LoginUser loginUser) {
        transferApplyService.originalDeptApprove(id, loginUser.getUserId(), opinion, approved);
        return Result.success();
    }

    /**
     * 目标部门审批
     */
    @PostMapping("/{id}/targetDeptApprove")
    public Result<Void> targetDeptApprove(
            @PathVariable Long id,
            @RequestParam String opinion,
            @RequestParam Boolean approved,
            @AuthenticationPrincipal LoginUser loginUser) {
        transferApplyService.targetDeptApprove(id, loginUser.getUserId(), opinion, approved);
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
        transferApplyService.hrConfirm(id, loginUser.getUserId(), opinion, approved);
        return Result.success();
    }
}
