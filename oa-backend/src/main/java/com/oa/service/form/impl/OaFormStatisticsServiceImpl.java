package com.oa.service.form.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.form.OaFormLog;
import com.oa.mapper.form.OaFormInstanceMapper;
import com.oa.mapper.form.OaFormLogMapper;
import com.oa.service.form.OaFormStatisticsService;
import com.oa.vo.form.FormStatisticsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 表单统计服务实现
 */
@Service
public class OaFormStatisticsServiceImpl extends ServiceImpl<OaFormLogMapper, OaFormLog> implements OaFormStatisticsService {

    @Autowired
    private OaFormInstanceMapper instanceMapper;

    @Override
    public FormStatisticsVO getStatistics(Long templateId) {
        FormStatisticsVO vo = new FormStatisticsVO();
        vo.setTemplateId(templateId);

        // 总数
        vo.setTotalCount(instanceMapper.countByCondition(templateId, null, null));

        // 各状态数量
        vo.setDraftCount(instanceMapper.countByCondition(templateId, null, 0));
        vo.setPendingCount(instanceMapper.countByCondition(templateId, null, 1));
        vo.setApprovingCount(instanceMapper.countByCondition(templateId, null, 2));
        vo.setPassedCount(instanceMapper.countByCondition(templateId, null, 3));
        vo.setRejectedCount(instanceMapper.countByCondition(templateId, null, 4));
        vo.setWithdrawnCount(instanceMapper.countByCondition(templateId, null, 5));

        // 今日数量
        LocalDate today = LocalDate.now();
        // TODO: 实现按日期统计

        // 本周数量
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        // TODO: 实现按日期统计

        // 本月数量
        LocalDate monthStart = today.withDayOfMonth(1);
        // TODO: 实现按日期统计

        return vo;
    }

    @Override
    public List<FormStatisticsVO> getTemplateStatistics() {
        // TODO: 获取所有模板的统计数据
        return new ArrayList<>();
    }

    @Override
    public List<FormStatisticsVO> getTrendStatistics(Long templateId, String type, String startDate, String endDate) {
        // TODO: 获取趋势统计数据
        return new ArrayList<>();
    }

    @Override
    public List<FormStatisticsVO> getDeptStatistics(Long templateId) {
        // TODO: 获取部门统计数据
        return new ArrayList<>();
    }

    @Override
    public List<OaFormLog> getOperationLogs(Long instanceId, Long templateId, int limit) {
        if (instanceId != null) {
            return baseMapper.selectByInstanceId(instanceId);
        } else if (templateId != null) {
            return baseMapper.selectByTemplateId(templateId, limit);
        }
        return new ArrayList<>();
    }
}
