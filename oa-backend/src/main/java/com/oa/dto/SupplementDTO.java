package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 补卡申请DTO
 */
@Data
public class SupplementDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请选择缺卡日期")
    private String attendanceDate;

    @NotNull(message = "请选择补卡类型")
    private Integer type;

    @NotBlank(message = "请选择补卡时间")
    private String supplementTime;

    @NotBlank(message = "请输入补卡原因")
    private String reason;

    private String[] attachments;
}
