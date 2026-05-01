package com.oa.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 转正申请VO
 */
@Data
public class HrRegularApplyVO {
    private Long id;

    private Long applicantId;

    private String applicantName;

    private Long deptId;

    private String deptName;

    private Long positionId;

    private String positionName;

    private LocalDate entryDate;

    private LocalDate probationStartDate;

    private LocalDate probationEndDate;

    private Integer probationMonths;

    private LocalDate regularDate;

    private String workSummary;

    private String achievements;

    private String selfEvaluation;

    private String improvements;

    private String attachment;

    private Long flowId;

    private Integer status;

    private String statusText;

    private Long leaderId;

    private String leaderName;

    private String leaderEvaluation;

    private Integer leaderScore;

    private String leaderOpinion;

    private LocalDateTime leaderTime;

    private Long hrId;

    private String hrName;

    private String hrOpinion;

    private LocalDateTime hrTime;

    private Long recordId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
