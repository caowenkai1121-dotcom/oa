package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报销申请VO
 */
@Data
public class ExpenseApplyVO {

    private Long id;

    private Long flowId;

    private Integer expenseType;

    private String expenseTypeText;

    private BigDecimal amount;

    private String reason;

    private String attachments;

    private Integer status;

    private String statusText;

    private Long applicantId;

    private String applicantName;

    private String deptName;

    private Long recordId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
