package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资产DTO
 */
@Data
public class AssetDTO {

    private Long id;

    @NotBlank(message = "资产编码不能为空")
    private String assetCode;

    @NotBlank(message = "资产名称不能为空")
    private String assetName;

    @NotNull(message = "资产类型不能为空")
    private Integer assetType;

    private String brand;

    private String model;

    private String specification;

    private String unit;

    private LocalDate purchaseDate;

    private BigDecimal purchasePrice;

    private String supplier;

    private Integer warrantyPeriod;

    private Integer status;

    private Long deptId;

    private String deptName;

    private Long userId;

    private String userName;

    private String location;

    private String remark;
}
