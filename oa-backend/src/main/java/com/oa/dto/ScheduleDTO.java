package com.oa.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日程DTO
 */
@Data
public class ScheduleDTO {

    private Long id;

    /**
     * 日程标题
     */
    private String title;

    /**
     * 日程内容
     */
    private String content;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 是否全天
     */
    private Integer allDay;

    /**
     * 提醒
     */
    private Integer reminder;

    /**
     * 地点
     */
    private String location;

    /**
     * 颜色标记
     */
    private String color;

    /**
     * 是否公开
     */
    private Integer isPublic;
}
