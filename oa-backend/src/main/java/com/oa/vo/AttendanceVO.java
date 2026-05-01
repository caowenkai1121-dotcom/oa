package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤VO
 */
@Data
public class AttendanceVO {

    private Long id;

    private Long userId;

    private String userName;

    private Long deptId;

    private String deptName;

    private LocalDate attendanceDate;

    private LocalDateTime clockIn;

    private LocalDateTime clockOut;

    /**
     * 上班状态：1正常 2迟到 3旷工
     */
    private Integer clockInStatus;

    private String clockInStatusText;

    /**
     * 下班状态：1正常 2早退 3旷工
     */
    private Integer clockOutStatus;

    private String clockOutStatusText;

    private BigDecimal workHours;

    private BigDecimal overtimeHours;

    private String remark;

    private LocalDateTime createTime;

    /**
     * 是否已上班打卡
     */
    private Boolean hasClockIn;

    /**
     * 是否已下班打卡
     */
    private Boolean hasClockOut;

    /**
     * 本月正常天数
     */
    private Integer normalDays;

    /**
     * 本月迟到天数
     */
    private Integer lateDays;

    /**
     * 本月早退天数
     */
    private Integer earlyDays;

    /**
     * 本月旷工天数
     */
    private Integer absentDays;
}
