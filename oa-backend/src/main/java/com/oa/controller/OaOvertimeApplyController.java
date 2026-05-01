package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.OvertimeApplyDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaOvertimeApplyService;
import com.oa.utils.RequestUtils;
import com.oa.vo.OvertimeApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 加班申请控制器
 */
@RestController
@RequestMapping("/approval/overtime")
public class OaOvertimeApplyController {

    @Autowired
    private OaOvertimeApplyService overtimeApplyService;

    @GetMapping("/list")
    public Result<IPage<OvertimeApplyVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<OvertimeApplyVO> page = new Page<>(pageNum, pageSize);
        return Result.success(overtimeApplyService.getUserPage(page, user.getUserId()));
    }

    @PostMapping
    public Result<Long> submit(@RequestBody @Validated OvertimeApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        return Result.success(overtimeApplyService.submitApply(dto, user.getUserId()));
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated OvertimeApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        overtimeApplyService.updateApply(dto, user.getUserId());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        overtimeApplyService.deleteApply(id, user.getUserId());
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<OvertimeApplyVO> detail(@PathVariable Long id) {
        return Result.success(overtimeApplyService.getDetail(id));
    }
}
