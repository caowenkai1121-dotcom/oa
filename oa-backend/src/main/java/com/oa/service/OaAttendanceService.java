package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.AttendanceQueryDTO;
import com.oa.dto.PageDTO;
import com.oa.dto.SupplementDTO;
import com.oa.vo.AttendanceVO;
import com.oa.vo.SupplementVO;

import java.util.Map;

/**
 * 考勤服务接口
 */
public interface OaAttendanceService {

    /**
     * 上班打卡
     */
    AttendanceVO clockIn(Long userId);

    /**
     * 下班打卡
     */
    AttendanceVO clockOut(Long userId);

    /**
     * 获取今日考勤状态
     */
    AttendanceVO getTodayStatus(Long userId);

    /**
     * 获取考勤记录列表
     */
    Page<AttendanceVO> getAttendanceList(AttendanceQueryDTO dto, Long userId);

    /**
     * 获取考勤统计
     */
    AttendanceVO getStatistics(Long userId, Integer year, Integer month);

    /**
     * 获取补卡统计数据
     */
    Map<String, Object> getSupplementStatistics(Long userId);

    /**
     * 获取补卡列表
     */
    Page<SupplementVO> getSupplementList(Long userId, PageDTO dto, String startDate, String endDate, Integer status);

    /**
     * 申请补卡
     */
    void applySupplement(Long userId, SupplementDTO dto);

    /**
     * 撤销补卡申请
     */
    void cancelSupplement(Long userId, Long id);

    /**
     * 获取补卡详情
     */
    SupplementVO getSupplementDetail(Long id);
}
