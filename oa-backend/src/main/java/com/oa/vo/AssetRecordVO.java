package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资产操作记录VO
 */
@Data
public class AssetRecordVO {

    private Long id;

    private Long assetId;

    private String assetCode;

    private String assetName;

    private Integer operationType;

    private String operationTypeName;

    private Long operatorId;

    private String operatorName;

    private Long fromUserId;

    private String fromUserName;

    private Long toUserId;

    private String toUserName;

    private String reason;

    private BigDecimal cost;

    private String result;

    private Integer status;

    private String statusText;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
