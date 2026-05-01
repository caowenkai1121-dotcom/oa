package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 财务台账实体
 */
@Data
@TableName("oa_ledger")
public class OaLedger {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务日期
     */
    private LocalDate businessDate;

    /**
     * 业务类型 1-收入 2-支出
     */
    private Integer businessType;

    /**
     * 业务分类
     */
    private String category;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 收款/付款方
     */
    private String counterparty;

    /**
     * 关联单据号
     */
    private String refNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 附件
     */
    private String attachment;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
