package com.oa.service;

import com.oa.dto.ScheduleDTO;
import com.oa.vo.ScheduleVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日程服务接口
 */
public interface OaScheduleService {

    /**
     * 创建日程
     */
    ScheduleVO create(Long userId, ScheduleDTO dto);

    /**
     * 更新日程
     */
    ScheduleVO update(Long userId, ScheduleDTO dto);

    /**
     * 删除日程
     */
    void delete(Long userId, Long id);

    /**
     * 获取日程详情
     */
    ScheduleVO getById(Long userId, Long id);

    /**
     * 获取指定时间范围的日程
     */
    List<ScheduleVO> getByTimeRange(Long userId, LocalDateTime start, LocalDateTime end);

    /**
     * 获取今日日程
     */
    List<ScheduleVO> getToday(Long userId);

    /**
     * 获取指定日期的日程
     */
    List<ScheduleVO> getByDate(Long userId, String date);
}
