package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 薪资DTO
 */
@Data
public class SalaryDTO {

    private Long id;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "年份不能为空")
    private Integer year;

    @NotNull(message = "月份不能为空")
    private Integer month;

    private BigDecimal baseSalary;

    private BigDecimal performanceSalary;

    private BigDecimal overtimePay;

    private BigDecimal bonus;

    private BigDecimal allowance;

    private BigDecimal socialInsurance;

    private BigDecimal housingFund;

    private BigDecimal incomeTax;

    private BigDecimal otherDeduct;

    private String remark;
}
