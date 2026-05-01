package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产VO
 */
@Data
public class AssetVO {

    private Long id;

    private String assetCode;

    private String assetName;

    private Integer assetType;

    private String assetTypeName;

    private String brand;

    private String model;

    private String specification;

    private String unit;

    private LocalDate purchaseDate;

    private BigDecimal purchasePrice;

    private String supplier;

    private Integer warrantyPeriod;

    private Integer status;

    private String statusText;

    private Long deptId;

    private String deptName;

    private Long userId;

    private String userName;

    private String location;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
