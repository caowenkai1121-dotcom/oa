package com.oa.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 考勤查询DTO
 */
@Data
public class AttendanceQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 年份
     */
    private Integer year;

    /**
     * 月份
     */
    private Integer month;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;
}
