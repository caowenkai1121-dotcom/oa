package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产主数据实体
 */
@Data
@TableName("oa_asset")
public class OaAsset {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资产编码
     */
    private String assetCode;

    /**
     * 资产名称
     */
    private String assetName;

    /**
     * 资产类型 1-办公设备 2-办公家具 3-电子设备 4-车辆 5-其他
     */
    private Integer assetType;

    /**
     * 品牌
     */
    private String brand;

    /**
     * 型号
     */
    private String model;

    /**
     * 规格
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 购置日期
     */
    private LocalDate purchaseDate;

    /**
     * 购置价格
     */
    private BigDecimal purchasePrice;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 保修期(月)
     */
    private Integer warrantyPeriod;

    /**
     * 状态 0-闲置 1-在用 2-维修中 3-报废
     */
    private Integer status;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 所属部门名称
     */
    private String deptName;

    /**
     * 使用人ID
     */
    private Long userId;

    /**
     * 使用人姓名
     */
    private String userName;

    /**
     * 存放位置
     */
    private String location;

    /**
     * 备注
     */
    private String remark;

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
