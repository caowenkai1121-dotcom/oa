package com.oa.service;

import java.util.List;
import java.util.Map;

/**
 * 统计服务接口
 */
public interface OaStatisticsService {

    /**
     * 获取审批统计数据
     */
    Map<String, Object> getApprovalStats();

    /**
     * 获取审批趋势数据
     */
    List<Map<String, Object>> getApprovalTrend();

    /**
     * 获取考勤统计
     */
    List<Map<String, Object>> getAttendanceStats();

    /**
     * 获取任务统计
     */
    List<Map<String, Object>> getTaskStats();

    /**
     * 获取仪表盘概览数据
     */
    Map<String, Object> getDashboardStats();
}
