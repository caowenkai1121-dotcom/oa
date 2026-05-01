package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资产操作记录实体
 */
@Data
@TableName("oa_asset_record")
public class OaAssetRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资产ID
     */
    private Long assetId;

    /**
     * 资产编码
     */
    private String assetCode;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 操作类型 1-领用 2-归还 3-维修 4-报废
     */
    private Integer operationType;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 原使用人ID
     */
    private Long fromUserId;

    /**
     * 原使用人姓名
     */
    private String fromUserName;

    /**
     * 新使用人ID
     */
    private Long toUserId;

    /**
     * 新使用人姓名
     */
    private String toUserName;

    /**
     * 操作原因
     */
    private String reason;

    /**
     * 费用(维修费用)
     */
    private BigDecimal cost;

    /**
     * 处理结果
     */
    private String result;

    /**
     * 状态 0-待处理 1-已完成
     */
    private Integer status;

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
}
