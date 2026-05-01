package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 个人审批统计VO
 */
@Data
public class PersonalApprovalStatisticsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String userName;
    private String deptName;
    private Integer approvalCount;
    private Integer avgTime;
}
