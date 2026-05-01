package com.oa.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.LeaveApplyDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaLeaveApplyService;
import com.oa.utils.RequestUtils;
import com.oa.vo.LeaveApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 请假申请控制器
 */
@RestController
@RequestMapping("/approval/leave")
public class OaLeaveApplyController {

    @Autowired
    private OaLeaveApplyService leaveApplyService;

    /**
     * 分页查询我的请假申请
     */
    @GetMapping("/list")
    public Result<IPage<LeaveApplyVO>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<LeaveApplyVO> page = new Page<>(pageNum, pageSize);
        return Result.success(leaveApplyService.getUserPage(page, user.getUserId()));
    }

    /**
     * 提交请假申请
     */
    @PostMapping
    public Result<Long> submit(@RequestBody @Validated LeaveApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        Long id = leaveApplyService.submitApply(dto, user.getUserId());
        return Result.success(id);
    }

    /**
     * 更新请假申请
     */
    @PutMapping
    public Result<Void> update(@RequestBody @Validated LeaveApplyDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        leaveApplyService.updateApply(dto, user.getUserId());
        return Result.success();
    }

    /**
     * 删除请假申请
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        leaveApplyService.deleteApply(id, user.getUserId());
        return Result.success();
    }

    /**
     * 获取请假申请详情
     */
    @GetMapping("/{id}")
    public Result<LeaveApplyVO> detail(@PathVariable Long id) {
        return Result.success(leaveApplyService.getDetail(id));
    }
}
