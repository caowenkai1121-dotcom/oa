package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.HrResignApplyDTO;
import com.oa.entity.OaHrHandoverItem;
import com.oa.security.LoginUser;
import com.oa.service.OaHrResignApplyService;
import com.oa.vo.HrResignApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 离职申请控制器
 */
@RestController
@RequestMapping("/hr/resign")
public class OaHrResignApplyController {

    @Autowired
    private OaHrResignApplyService resignApplyService;

    /**
     * 分页查询离职申请列表
     */
    @GetMapping("/list")
    public Result<IPage<HrResignApplyVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal LoginUser loginUser) {
        Page<HrResignApplyVO> page = new Page<>(pageNum, pageSize);
        IPage<HrResignApplyVO> result = resignApplyService.getPage(page, loginUser.getUserId(), status, keyword);
        return Result.success(result);
    }

    /**
     * 获取离职申请详情
     */
    @GetMapping("/{id}")
    public Result<HrResignApplyVO> getDetail(@PathVariable Long id) {
        HrResignApplyVO vo = resignApplyService.getDetail(id);
        return Result.success(vo);
    }

    /**
     * 提交离职申请
     */
    @PostMapping
    public Result<Long> submitApply(@Valid @RequestBody HrResignApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        Long id = resignApplyService.submitApply(dto, loginUser.getUserId());
        return Result.success(id);
    }

    /**
     * 更新离职申请
     */
    @PutMapping
    public Result<Void> updateApply(@Valid @RequestBody HrResignApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        resignApplyService.updateApply(dto, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 删除离职申请
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteApply(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        resignApplyService.deleteApply(id, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 直属领导审批
     */
    @PostMapping("/{id}/leaderApprove")
    public Result<Void> leaderApprove(
            @PathVariable Long id,
            @RequestParam String opinion,
            @RequestParam Boolean approved,
            @AuthenticationPrincipal LoginUser loginUser) {
        resignApplyService.leaderApprove(id, loginUser.getUserId(), opinion, approved);
        return Result.success();
    }

    /**
     * 工作交接确认
     */
    @PostMapping("/{id}/handoverConfirm")
    public Result<Void> handoverConfirm(@PathVariable Long id,
                                        @AuthenticationPrincipal LoginUser loginUser) {
        resignApplyService.handoverConfirm(id, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 财务确认
     */
    @PostMapping("/{id}/financeConfirm")
    public Result<Void> financeConfirm(
            @PathVariable Long id,
            @RequestParam String opinion,
            @AuthenticationPrincipal LoginUser loginUser) {
        resignApplyService.financeConfirm(id, loginUser.getUserId(), opinion);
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
        resignApplyService.hrConfirm(id, loginUser.getUserId(), opinion, approved);
        return Result.success();
    }

    /**
     * 添加交接项
     */
    @PostMapping("/{id}/handoverItems")
    public Result<Void> addHandoverItem(@PathVariable Long id,
                                        @RequestBody List<OaHrHandoverItem> items) {
        resignApplyService.addHandoverItem(id, items);
        return Result.success();
    }

    /**
     * 更新交接项状态
     */
    @PutMapping("/handoverItem/{itemId}")
    public Result<Void> updateHandoverItemStatus(
            @PathVariable Long itemId,
            @RequestParam Integer status,
            @RequestParam(required = false) Long receiverId) {
        resignApplyService.updateHandoverItemStatus(itemId, status, receiverId);
        return Result.success();
    }

    /**
     * 获取员工资产列表
     */
    @GetMapping("/userAssets/{userId}")
    public Result<List<HrResignApplyVO.AssetReturnVO>> getUserAssets(@PathVariable Long userId) {
        List<HrResignApplyVO.AssetReturnVO> assets = resignApplyService.getUserAssets(userId);
        return Result.success(assets);
    }
}
