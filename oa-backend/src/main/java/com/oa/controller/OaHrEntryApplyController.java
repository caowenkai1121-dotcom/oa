package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.HrEntryApplyDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaHrEntryApplyService;
import com.oa.vo.HrEntryApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 入职申请控制器
 */
@RestController
@RequestMapping("/hr/entry")
public class OaHrEntryApplyController {

    @Autowired
    private OaHrEntryApplyService entryApplyService;

    /**
     * 分页查询入职申请列表
     */
    @GetMapping("/list")
    public Result<IPage<HrEntryApplyVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal LoginUser loginUser) {
        Page<HrEntryApplyVO> page = new Page<>(pageNum, pageSize);
        IPage<HrEntryApplyVO> result = entryApplyService.getPage(page, loginUser.getUserId(), status, keyword);
        return Result.success(result);
    }

    /**
     * 获取入职申请详情
     */
    @GetMapping("/{id}")
    public Result<HrEntryApplyVO> getDetail(@PathVariable Long id) {
        HrEntryApplyVO vo = entryApplyService.getDetail(id);
        return Result.success(vo);
    }

    /**
     * 提交入职申请
     */
    @PostMapping
    public Result<Long> submitApply(@Valid @RequestBody HrEntryApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        Long id = entryApplyService.submitApply(dto, loginUser.getUserId());
        return Result.success(id);
    }

    /**
     * 更新入职申请
     */
    @PutMapping
    public Result<Void> updateApply(@Valid @RequestBody HrEntryApplyDTO dto,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        entryApplyService.updateApply(dto, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 删除入职申请
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteApply(@PathVariable Long id,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        entryApplyService.deleteApply(id, loginUser.getUserId());
        return Result.success();
    }

    /**
     * 审批通过后创建用户账号
     */
    @PostMapping("/{id}/createUser")
    public Result<Long> createUserAccount(@PathVariable Long id,
                                          @AuthenticationPrincipal LoginUser loginUser) {
        Long userId = entryApplyService.createUserAccount(id);
        return Result.success(userId);
    }
}
