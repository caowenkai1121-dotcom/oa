package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤实体
 */
@Data
@TableName("oa_attendance")
public class OaAttendance implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 考勤日期
     */
    private LocalDate attendanceDate;

    /**
     * 上班打卡时间
     */
    private LocalDateTime clockIn;

    /**
     * 下班打卡时间
     */
    private LocalDateTime clockOut;

    /**
     * 上班状态：1正常 2迟到 3旷工
     */
    private Integer clockInStatus;

    /**
     * 下班状态：1正常 2早退 3旷工
     */
    private Integer clockOutStatus;

    /**
     * 工作时长(小时)
     */
    private BigDecimal workHours;

    /**
     * 加班时长(小时)
     */
    private BigDecimal overtimeHours;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
