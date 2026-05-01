package com.oa.controller.form;

import com.oa.common.Result;
import com.oa.entity.form.OaFormLog;
import com.oa.service.form.OaFormStatisticsService;
import com.oa.vo.form.FormStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 表单统计控制器
 */
@RestController
@RequestMapping("/form/statistics")
public class OaFormStatisticsController {

    @Autowired
    private OaFormStatisticsService statisticsService;

    /**
     * 获取表单统计概览
     */
    @GetMapping("/overview")
    public Result<FormStatisticsVO> getStatistics(@RequestParam(required = false) Long templateId) {
        return Result.success(statisticsService.getStatistics(templateId));
    }

    /**
     * 获取各模板统计
     */
    @GetMapping("/template")
    public Result<List<FormStatisticsVO>> getTemplateStatistics() {
        return Result.success(statisticsService.getTemplateStatistics());
    }

    /**
     * 获取趋势统计
     */
    @GetMapping("/trend")
    public Result<List<FormStatisticsVO>> getTrendStatistics(
            @RequestParam(required = false) Long templateId,
            @RequestParam(defaultValue = "day") String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(statisticsService.getTrendStatistics(templateId, type, startDate, endDate));
    }

    /**
     * 获取部门统计
     */
    @GetMapping("/dept")
    public Result<List<FormStatisticsVO>> getDeptStatistics(@RequestParam(required = false) Long templateId) {
        return Result.success(statisticsService.getDeptStatistics(templateId));
    }

    /**
     * 获取操作日志
     */
    @GetMapping("/log")
    public Result<List<OaFormLog>> getOperationLogs(
            @RequestParam(required = false) Long instanceId,
            @RequestParam(required = false) Long templateId,
            @RequestParam(defaultValue = "50") int limit) {
        return Result.success(statisticsService.getOperationLogs(instanceId, templateId, limit));
    }
}
