package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 资产归还记录实体
 */
@Data
@TableName("oa_hr_asset_return")
public class OaHrAssetReturn implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 离职申请ID
     */
    private Long resignId;

    /**
     * 资产ID
     */
    private Long assetId;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产编码
     */
    private String assetCode;

    /**
     * 领用时间
     */
    private LocalDateTime receiveTime;

    /**
     * 归还状态：0待归还 1已归还 2损坏赔偿 3丢失
     */
    private Integer returnStatus;

    /**
     * 归还时间
     */
    private LocalDateTime returnTime;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
