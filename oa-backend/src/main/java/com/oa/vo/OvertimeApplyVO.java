package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 加班申请VO
 */
@Data
public class OvertimeApplyVO {

    private Long id;

    private Long flowId;

    private Integer overtimeType;

    private String overtimeTypeText;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private BigDecimal duration;

    private String reason;

    private Integer compensateType;

    private String compensateTypeText;

    private Integer status;

    private String statusText;

    private Long applicantId;

    private String applicantName;

    private String deptName;

    private Long recordId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
