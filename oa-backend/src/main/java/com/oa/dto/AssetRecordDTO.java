package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 资产操作记录DTO
 */
@Data
public class AssetRecordDTO {

    private Long id;

    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    private Integer operationType;

    private Long toUserId;

    private String toUserName;

    private String reason;

    private BigDecimal cost;

    private String result;

    private Integer status;
}
