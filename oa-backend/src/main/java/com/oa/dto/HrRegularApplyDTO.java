package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 转正申请DTO
 */
@Data
public class HrRegularApplyDTO {
    /**
     * ID（更新时必填）
     */
    private Long id;

    /**
     * 申请转正日期
     */
    @NotNull(message = "申请转正日期不能为空")
    private LocalDate regularDate;

    /**
     * 试用期工作总结
     */
    private String workSummary;

    /**
     * 工作成果
     */
    private String achievements;

    /**
     * 自我评价
     */
    private String selfEvaluation;

    /**
     * 改进方向
     */
    private String improvements;

    /**
     * 附件
     */
    private String attachment;

    /**
     * 审批流程ID
     */
    private Long flowId;

    /**
     * 是否立即提交
     */
    private Boolean submitNow;
}
