package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 审批提交DTO
 */
@Data
public class ApprovalSubmitDTO {

    /**
     * 业务类型：LEAVE/OVERTIME/TRAVEL/EXPENSE/PURCHASE
     */
    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    /**
     * 流程ID
     */
    @NotNull(message = "流程ID不能为空")
    private Long flowId;

    /**
     * 申请标题
     */
    @NotBlank(message = "申请标题不能为空")
    private String title;

    /**
     * 申请内容
     */
    private String content;

    /**
     * 紧急程度：1普通 2紧急 3非常紧急
     */
    private Integer urgentLevel;

    /**
     * 表单数据JSON
     */
    private String formData;

    /**
     * 业务数据JSON（各种申请的具体数据）
     */
    private String businessData;
}
