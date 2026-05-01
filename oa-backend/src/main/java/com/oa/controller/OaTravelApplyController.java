package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.TravelApplyDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaTravelApplyService;
import com.oa.utils.RequestUtils;
import com.oa.vo.TravelApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 出差申请控制器
 */
@RestController
@RequestMapping("/approval/travel")
public class OaTravelApplyController {

    @Autowired
    private OaTravelApplyService travelApplyService;

    @GetMapping("/list")
    public Result<IPage<TravelApplyVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<TravelApplyVO> page = new Page<>(pageNum, pageSize);
        return Result.success(travelApplyService.getUserPage(page, user.getUserId()));
    }

    @PostMapping
    public Result<Long> submit(@RequestBody @Validated TravelApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        return Result.success(travelApplyService.submitApply(dto, user.getUserId()));
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated TravelApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        travelApplyService.updateApply(dto, user.getUserId());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        travelApplyService.deleteApply(id, user.getUserId());
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<TravelApplyVO> detail(@PathVariable Long id) {
        return Result.success(travelApplyService.getDetail(id));
    }
}
