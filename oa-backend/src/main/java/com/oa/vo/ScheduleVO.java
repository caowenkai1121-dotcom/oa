package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日程VO
 */
@Data
public class ScheduleVO {

    private Long id;

    private Long userId;

    private String title;

    private String content;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer allDay;

    private String allDayText;

    private Integer reminder;

    private String reminderText;

    private String location;

    private String color;

    private Integer isPublic;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
