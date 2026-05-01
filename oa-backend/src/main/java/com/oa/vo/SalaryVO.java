package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 薪资VO
 */
@Data
public class SalaryVO {

    private Long id;

    private Long userId;

    private String userName;

    private String deptName;

    private Integer year;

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

    private BigDecimal actualSalary;

    private Integer status;

    private String statusText;

    private String remark;

    private LocalDateTime createTime;
}
