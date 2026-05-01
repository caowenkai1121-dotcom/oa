package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 出差申请VO
 */
@Data
public class TravelApplyVO {

    private Long id;

    private Long flowId;

    private String destination;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer duration;

    private String reason;

    private String companions;

    private BigDecimal budget;

    private Integer status;

    private String statusText;

    private Long applicantId;

    private String applicantName;

    private String deptName;

    private Long recordId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
