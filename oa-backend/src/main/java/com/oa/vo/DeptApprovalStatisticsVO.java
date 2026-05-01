package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 部门审批统计VO
 */
@Data
public class DeptApprovalStatisticsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long deptId;
    private String deptName;
    private Integer totalCount;
    private Integer passedCount;
    private Integer rejectedCount;
    private Integer pendingCount;
    private Integer passRate;
    private Integer avgProcessTime;
    private Integer timeoutCount;
}
