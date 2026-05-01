package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.dto.ScheduleDTO;
import com.oa.entity.OaSchedule;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaScheduleMapper;
import com.oa.service.OaScheduleService;
import com.oa.vo.ScheduleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 日程服务实现
 */
@Service
public class OaScheduleServiceImpl implements OaScheduleService {

    @Autowired
    private OaScheduleMapper scheduleMapper;

    @Override
    public ScheduleVO create(Long userId, ScheduleDTO dto) {
        OaSchedule schedule = new OaSchedule();
        schedule.setUserId(userId);
        schedule.setTitle(dto.getTitle());
        schedule.setContent(dto.getContent());
        schedule.setStartTime(dto.getStartTime());
        schedule.setEndTime(dto.getEndTime());
        schedule.setAllDay(dto.getAllDay() != null ? dto.getAllDay() : 0);
        schedule.setReminder(dto.getReminder() != null ? dto.getReminder() : 0);
        schedule.setLocation(dto.getLocation());
        schedule.setColor(dto.getColor());
        schedule.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : 0);
        scheduleMapper.insert(schedule);
        return convertToVO(schedule);
    }

    @Override
    public ScheduleVO update(Long userId, ScheduleDTO dto) {
        OaSchedule schedule = scheduleMapper.selectById(dto.getId());
        if (schedule == null) {
            throw new BusinessException("日程不存在");
        }
        if (!schedule.getUserId().equals(userId)) {
            throw new BusinessException("无权修改此日程");
        }
        schedule.setTitle(dto.getTitle());
        schedule.setContent(dto.getContent());
        schedule.setStartTime(dto.getStartTime());
        schedule.setEndTime(dto.getEndTime());
        schedule.setAllDay(dto.getAllDay());
        schedule.setReminder(dto.getReminder());
        schedule.setLocation(dto.getLocation());
        schedule.setColor(dto.getColor());
        schedule.setIsPublic(dto.getIsPublic());
        scheduleMapper.updateById(schedule);
        return convertToVO(schedule);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaSchedule schedule = scheduleMapper.selectById(id);
        if (schedule == null) {
            throw new BusinessException("日程不存在");
        }
        if (!schedule.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此日程");
        }
        scheduleMapper.deleteById(id);
    }

    @Override
    public ScheduleVO getById(Long userId, Long id) {
        OaSchedule schedule = scheduleMapper.selectById(id);
        if (schedule == null || !schedule.getUserId().equals(userId)) {
            return null;
        }
        return convertToVO(schedule);
    }

    @Override
    public List<ScheduleVO> getByTimeRange(Long userId, LocalDateTime start, LocalDateTime end) {
        List<OaSchedule> schedules = scheduleMapper.selectByUserIdAndTimeRange(userId, start, end);
        return schedules.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<ScheduleVO> getToday(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        LambdaQueryWrapper<OaSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSchedule::getUserId, userId)
                .and(w -> w
                        .between(OaSchedule::getStartTime, startOfDay, endOfDay)
                        .or()
                        .between(OaSchedule::getEndTime, startOfDay, endOfDay)
                        .or()
                        .nested(n -> n
                                .le(OaSchedule::getStartTime, startOfDay)
                                .ge(OaSchedule::getEndTime, endOfDay))
                )
                .orderByAsc(OaSchedule::getStartTime);

        List<OaSchedule> schedules = scheduleMapper.selectList(wrapper);
        return schedules.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<ScheduleVO> getByDate(Long userId, String date) {
        LocalDate targetDate = LocalDate.parse(date);
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        LambdaQueryWrapper<OaSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSchedule::getUserId, userId)
                .and(w -> w
                        .between(OaSchedule::getStartTime, startOfDay, endOfDay)
                        .or()
                        .between(OaSchedule::getEndTime, startOfDay, endOfDay)
                        .or()
                        .nested(n -> n
                                .le(OaSchedule::getStartTime, startOfDay)
                                .ge(OaSchedule::getEndTime, endOfDay))
                )
                .orderByAsc(OaSchedule::getStartTime);

        List<OaSchedule> schedules = scheduleMapper.selectList(wrapper);
        return schedules.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    private ScheduleVO convertToVO(OaSchedule schedule) {
        ScheduleVO vo = new ScheduleVO();
        vo.setId(schedule.getId());
        vo.setUserId(schedule.getUserId());
        vo.setTitle(schedule.getTitle());
        vo.setContent(schedule.getContent());
        vo.setStartTime(schedule.getStartTime());
        vo.setEndTime(schedule.getEndTime());
        vo.setAllDay(schedule.getAllDay());
        vo.setAllDayText(schedule.getAllDay() != null && schedule.getAllDay() == 1 ? "是" : "否");
        vo.setReminder(schedule.getReminder());
        vo.setReminderText(getReminderText(schedule.getReminder()));
        vo.setLocation(schedule.getLocation());
        vo.setColor(schedule.getColor());
        vo.setIsPublic(schedule.getIsPublic());
        vo.setCreateTime(schedule.getCreateTime());
        vo.setUpdateTime(schedule.getUpdateTime());
        return vo;
    }

    private String getReminderText(Integer reminder) {
        if (reminder == null || reminder == 0) return "不提醒";
        switch (reminder) {
            case 1: return "提前5分钟";
            case 2: return "提前15分钟";
            case 3: return "提前30分钟";
            case 4: return "提前1小时";
            default: return "不提醒";
        }
    }
}
