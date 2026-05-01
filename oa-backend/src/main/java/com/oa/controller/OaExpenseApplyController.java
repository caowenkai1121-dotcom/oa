package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.ExpenseApplyDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaExpenseApplyService;
import com.oa.utils.RequestUtils;
import com.oa.vo.ExpenseApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 报销申请控制器
 */
@RestController
@RequestMapping("/approval/expense")
public class OaExpenseApplyController {

    @Autowired
    private OaExpenseApplyService expenseApplyService;

    @GetMapping("/list")
    public Result<IPage<ExpenseApplyVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<ExpenseApplyVO> page = new Page<>(pageNum, pageSize);
        return Result.success(expenseApplyService.getUserPage(page, user.getUserId()));
    }

    @PostMapping
    public Result<Long> submit(@RequestBody @Validated ExpenseApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        return Result.success(expenseApplyService.submitApply(dto, user.getUserId()));
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated ExpenseApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        expenseApplyService.updateApply(dto, user.getUserId());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        expenseApplyService.deleteApply(id, user.getUserId());
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<ExpenseApplyVO> detail(@PathVariable Long id) {
        return Result.success(expenseApplyService.getDetail(id));
    }
}
