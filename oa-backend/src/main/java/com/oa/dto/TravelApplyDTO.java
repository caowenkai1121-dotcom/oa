package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 出差申请DTO
 */
@Data
public class TravelApplyDTO {

    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 出差目的地
     */
    @NotBlank(message = "出差目的地不能为空")
    private String destination;

    /**
     * 开始日期
     */
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    /**
     * 出差天数
     */
    @NotNull(message = "出差天数不能为空")
    private Integer duration;

    /**
     * 出差事由
     */
    @NotBlank(message = "出差事由不能为空")
    private String reason;

    /**
     * 随行人员ID列表
     */
    private List<Long> companions;

    /**
     * 费用预算
     */
    private BigDecimal budget;

    /**
     * 紧急程度
     */
    private Integer urgentLevel;

    /**
     * 是否直接提交
     */
    private Boolean submitNow = true;
}
