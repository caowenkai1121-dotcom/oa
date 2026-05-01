package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 出差申请实体
 */
@Data
@TableName("oa_travel_apply")
public class OaTravelApply implements Serializable {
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
     * 出差目的地
     */
    private String destination;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 出差天数
     */
    private Integer duration;

    /**
     * 出差事由
     */
    private String reason;

    /**
     * 随行人员ID
     */
    private String companions;

    /**
     * 费用预算
     */
    private BigDecimal budget;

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
