package com.oa.vo.form;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 表单统计VO
 */
@Data
public class FormStatisticsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 总提交数
     */
    private Long totalCount;

    /**
     * 草稿数
     */
    private Long draftCount;

    /**
     * 待审批数
     */
    private Long pendingCount;

    /**
     * 审批中数
     */
    private Long approvingCount;

    /**
     * 已通过数
     */
    private Long passedCount;

    /**
     * 已拒绝数
     */
    private Long rejectedCount;

    /**
     * 已撤回数
     */
    private Long withdrawnCount;

    /**
     * 本月新增数
     */
    private Long monthCount;

    /**
     * 本周新增数
     */
    private Long weekCount;

    /**
     * 今日新增数
     */
    private Long todayCount;

    /**
     * 平均审批时长（小时）
     */
    private BigDecimal avgApprovalDuration;
}
