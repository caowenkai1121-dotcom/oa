package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 薪资实体
 */
@Data
@TableName("oa_salary")
public class OaSalary {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 年份
     */
    private Integer year;

    /**
     * 月份
     */
    private Integer month;

    /**
     * 基本工资
     */
    private BigDecimal baseSalary;

    /**
     * 绩效工资
     */
    private BigDecimal performanceSalary;

    /**
     * 加班费
     */
    private BigDecimal overtimePay;

    /**
     * 奖金
     */
    private BigDecimal bonus;

    /**
     * 补贴
     */
    private BigDecimal allowance;

    /**
     * 社保扣款
     */
    private BigDecimal socialInsurance;

    /**
     * 公积金扣款
     */
    private BigDecimal housingFund;

    /**
     * 个税扣款
     */
    private BigDecimal incomeTax;

    /**
     * 其他扣款
     */
    private BigDecimal otherDeduct;

    /**
     * 实发工资
     */
    private BigDecimal actualSalary;

    /**
     * 状态 0-未发放 1-已发放
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
