package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 加班申请实体
 */
@Data
@TableName("oa_overtime_apply")
public class OaOvertimeApply implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 加班类型：1工作日加班 2周末加班 3节假日加班
     */
    private Integer overtimeType;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 加班时长(小时)
     */
    private BigDecimal duration;

    /**
     * 加班原因
     */
    private String reason;

    /**
     * 补偿方式：1调休 2加班费
     */
    private Integer compensateType;

    /**
     * 表单数据JSON
     */
    private String formData;

    /**
     * 状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
