package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

/**
 * 报销申请DTO
 */
@Data
public class ExpenseApplyDTO {

    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 报销类型：1差旅费 2交通费 3餐饮费 4办公费 5其他
     */
    @NotNull(message = "报销类型不能为空")
    private Integer expenseType;

    /**
     * 报销金额
     */
    @NotNull(message = "报销金额不能为空")
    @Positive(message = "报销金额必须大于0")
    private BigDecimal amount;

    /**
     * 报销事由
     */
    @NotBlank(message = "报销事由不能为空")
    private String reason;

    /**
     * 附件列表
     */
    private List<String> attachments;

    /**
     * 紧急程度
     */
    private Integer urgentLevel;

    /**
     * 是否直接提交
     */
    private Boolean submitNow = true;
}
