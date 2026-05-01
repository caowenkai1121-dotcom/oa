package com.oa.service.form;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.entity.form.OaFormLog;
import com.oa.vo.form.FormStatisticsVO;

import java.util.List;

/**
 * 表单统计服务接口
 */
public interface OaFormStatisticsService extends IService<OaFormLog> {

    /**
     * 获取表单统计概览
     */
    FormStatisticsVO getStatistics(Long templateId);

    /**
     * 获取各模板统计
     */
    List<FormStatisticsVO> getTemplateStatistics();

    /**
     * 获取趋势统计（按天/周/月）
     */
    List<FormStatisticsVO> getTrendStatistics(Long templateId, String type, String startDate, String endDate);

    /**
     * 获取部门统计
     */
    List<FormStatisticsVO> getDeptStatistics(Long templateId);

    /**
     * 获取操作日志
     */
    List<OaFormLog> getOperationLogs(Long instanceId, Long templateId, int limit);
}
