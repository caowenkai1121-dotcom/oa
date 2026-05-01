package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 请假申请VO
 */
@Data
public class LeaveApplyVO {

    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 请假类型
     */
    private Integer leaveType;

    private String leaveTypeText;

    /**
     * 开始时间
     */
    private LocalDateTime startDate;

    /**
     * 结束时间
     */
    private LocalDateTime endDate;

    /**
     * 请假时长(天)
     */
    private BigDecimal duration;

    /**
     * 请假原因
     */
    private String reason;

    /**
     * 附件
     */
    private String attachment;

    /**
     * 状态
     */
    private Integer status;

    private String statusText;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 审批记录ID
     */
    private Long recordId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
