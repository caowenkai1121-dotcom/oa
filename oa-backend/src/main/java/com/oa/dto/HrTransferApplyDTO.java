package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 调动申请DTO
 */
@Data
public class HrTransferApplyDTO {
    /**
     * ID（更新时必填）
     */
    private Long id;

    /**
     * 调动类型：1部门调动 2岗位调动 3部门+岗位调动 4晋升 5降职
     */
    @NotNull(message = "调动类型不能为空")
    private Integer transferType;

    /**
     * 目标部门ID
     */
    @NotNull(message = "目标部门不能为空")
    private Long targetDeptId;

    /**
     * 目标岗位ID
     */
    @NotNull(message = "目标岗位不能为空")
    private Long targetPositionId;

    /**
     * 目标岗位名称
     */
    private String targetPositionName;

    /**
     * 原薪资
     */
    private BigDecimal originalSalary;

    /**
     * 目标薪资
     */
    private BigDecimal targetSalary;

    /**
     * 生效日期
     */
    @NotNull(message = "生效日期不能为空")
    private LocalDate effectiveDate;

    /**
     * 调动原因
     */
    @NotNull(message = "调动原因不能为空")
    private String transferReason;

    /**
     * 工作交接说明
     */
    private String workHandover;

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
