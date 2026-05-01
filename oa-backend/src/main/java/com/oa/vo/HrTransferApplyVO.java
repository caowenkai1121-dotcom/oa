package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 调动申请VO
 */
@Data
public class HrTransferApplyVO {
    private Long id;

    private Long applicantId;

    private String applicantName;

    private Integer transferType;

    private String transferTypeText;

    private Long originalDeptId;

    private String originalDeptName;

    private Long originalPositionId;

    private String originalPositionName;

    private BigDecimal originalSalary;

    private Long targetDeptId;

    private String targetDeptName;

    private Long targetPositionId;

    private String targetPositionName;

    private BigDecimal targetSalary;

    private LocalDate effectiveDate;

    private String transferReason;

    private String workHandover;

    private String attachment;

    private Long flowId;

    private Integer status;

    private String statusText;

    private Long originalDeptLeaderId;

    private String originalDeptLeaderName;

    private String originalDeptOpinion;

    private LocalDateTime originalDeptTime;

    private Long targetDeptLeaderId;

    private String targetDeptLeaderName;

    private String targetDeptOpinion;

    private LocalDateTime targetDeptTime;

    private Long hrId;

    private String hrName;

    private String hrOpinion;

    private LocalDateTime hrTime;

    private Long recordId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
