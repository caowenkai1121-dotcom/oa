package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.AgentSettingDTO;
import com.oa.dto.PageDTO;
import com.oa.security.LoginUser;
import com.oa.service.ApprovalAgentService;
import com.oa.vo.AgentRecordVO;
import com.oa.vo.AgentSettingVO;
import com.oa.vo.ApprovalStatisticsVO;
import com.oa.vo.DeptApprovalStatisticsVO;
import com.oa.vo.PersonalApprovalStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批代理和统计控制器
 */
@RestController
@RequestMapping("/approval")
public class ApprovalAgentController {

    @Autowired
    private ApprovalAgentService approvalAgentService;

    // ==================== 审批代理相关 ====================

    /**
     * 获取代理人设置
     */
    @GetMapping("/agent/setting")
    public Result<AgentSettingVO> getAgentSetting(@AuthenticationPrincipal LoginUser loginUser) {
        AgentSettingVO setting = approvalAgentService.getAgentSetting(loginUser.getUserId());
        return Result.success(setting);
    }

    /**
     * 设置审批代理人
     */
    @PostMapping("/agent")
    public Result<Void> setAgent(@AuthenticationPrincipal LoginUser loginUser,
                                  @RequestBody AgentSettingDTO dto) {
        approvalAgentService.setAgent(loginUser.getUserId(), dto);
        return Result.success();
    }

    /**
     * 取消审批代理
     */
    @DeleteMapping("/agent")
    public Result<Void> cancelAgent(@AuthenticationPrincipal LoginUser loginUser) {
        approvalAgentService.cancelAgent(loginUser.getUserId());
        return Result.success();
    }

    /**
     * 获取代理记录
     */
    @GetMapping("/agent/records")
    public Result<List<AgentRecordVO>> getAgentRecords(@AuthenticationPrincipal LoginUser loginUser,
                                                        PageDTO dto) {
        Page<AgentRecordVO> page = approvalAgentService.getAgentRecords(loginUser.getUserId(), dto);
        return Result.success(page.getRecords(), page.getTotal());
    }

    // ==================== 审批统计相关 ====================

    /**
     * 获取审批效率统计
     */
    @GetMapping("/statistics")
    public Result<ApprovalStatisticsVO> getApprovalStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        ApprovalStatisticsVO stats = approvalAgentService.getApprovalStatistics(startDate, endDate);
        return Result.success(stats);
    }

    /**
     * 获取部门审批统计
     */
    @GetMapping("/statistics/dept")
    public Result<List<DeptApprovalStatisticsVO>> getDeptApprovalStatistics(
            @RequestParam(required = false) Long deptId) {
        List<DeptApprovalStatisticsVO> stats = approvalAgentService.getDeptApprovalStatistics(deptId);
        return Result.success(stats);
    }

    /**
     * 获取个人审批统计
     */
    @GetMapping("/statistics/personal")
    public Result<List<PersonalApprovalStatisticsVO>> getPersonalApprovalStatistics(
            @RequestParam(defaultValue = "count") String type) {
        List<PersonalApprovalStatisticsVO> stats = approvalAgentService.getPersonalApprovalStatistics(type);
        return Result.success(stats);
    }
}
