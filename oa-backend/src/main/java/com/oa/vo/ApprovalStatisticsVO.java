package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 审批统计VO
 */
@Data
public class ApprovalStatisticsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer totalCount;
    private Integer passedCount;
    private Integer rejectedCount;
    private Integer timeoutCount;
    private Integer avgProcessTime;
    private Integer avgProcessTimeTrend;
    private Integer passRate;
    private Integer onTimeRate;
}
