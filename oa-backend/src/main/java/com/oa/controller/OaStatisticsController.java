package com.oa.controller;

import com.oa.common.Result;
import com.oa.service.OaStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计分析控制器
 */
@RestController
@RequestMapping("/statistics")
public class OaStatisticsController {

    @Autowired
    private OaStatisticsService statisticsService;

    /**
     * 获取审批统计数据
     */
    @GetMapping("/approval")
    public Result<Map<String, Object>> getApprovalStats() {
        Map<String, Object> stats = statisticsService.getApprovalStats();
        return Result.success(stats);
    }

    /**
     * 获取审批趋势数据
     */
    @GetMapping("/approval/trend")
    public Result<List<Map<String, Object>>> getApprovalTrend() {
        List<Map<String, Object>> trend = statisticsService.getApprovalTrend();
        return Result.success(trend);
    }

    /**
     * 获取考勤统计
     */
    @GetMapping("/attendance")
    public Result<List<Map<String, Object>>> getAttendanceStats() {
        List<Map<String, Object>> stats = statisticsService.getAttendanceStats();
        return Result.success(stats);
    }

    /**
     * 获取任务统计
     */
    @GetMapping("/task")
    public Result<List<Map<String, Object>>> getTaskStats() {
        List<Map<String, Object>> stats = statisticsService.getTaskStats();
        return Result.success(stats);
    }

    /**
     * 获取仪表盘概览数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = statisticsService.getDashboardStats();
        return Result.success(stats);
    }
}
