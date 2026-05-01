package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报销申请实体
 */
@Data
@TableName("oa_expense_apply")
public class OaExpenseApply implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 报销类型：1差旅费 2交通费 3餐饮费 4办公费 5其他
     */
    private Integer expenseType;

    /**
     * 报销金额
     */
    private BigDecimal amount;

    /**
     * 报销事由
     */
    private String reason;

    /**
     * 附件列表
     */
    private String attachments;

    /**
     * 表单数据JSON
     */
    private String formData;

    /**
     * 状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
