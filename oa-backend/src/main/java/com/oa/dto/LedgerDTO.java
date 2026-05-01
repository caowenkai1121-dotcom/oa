package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 台账DTO
 */
@Data
public class LedgerDTO {

    private Long id;

    @NotNull(message = "业务日期不能为空")
    private LocalDate businessDate;

    @NotNull(message = "业务类型不能为空")
    private Integer businessType;

    private String category;

    private String summary;

    @NotNull(message = "金额不能为空")
    private BigDecimal amount;

    private String counterparty;

    private String refNo;

    private String remark;

    private String attachment;
}
