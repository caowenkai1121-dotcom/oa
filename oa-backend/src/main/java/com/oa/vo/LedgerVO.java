package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 台账VO
 */
@Data
public class LedgerVO {

    private Long id;

    private LocalDate businessDate;

    private Integer businessType;

    private String businessTypeText;

    private String category;

    private String summary;

    private BigDecimal amount;

    private String counterparty;

    private String refNo;

    private String remark;

    private String attachment;

    private Long createBy;

    private String createByName;

    private LocalDateTime createTime;
}
