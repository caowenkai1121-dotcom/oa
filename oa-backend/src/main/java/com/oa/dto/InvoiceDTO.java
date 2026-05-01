package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 发票DTO
 */
@Data
public class InvoiceDTO {

    private Long id;

    /**
     * 发票号码
     */
    @NotBlank(message = "发票号码不能为空")
    private String invoiceNo;

    /**
     * 发票代码
     */
    private String invoiceCode;

    /**
     * 发票类型
     */
    @NotNull(message = "发票类型不能为空")
    private Integer invoiceType;

    /**
     * 发票抬头
     */
    @NotBlank(message = "发票抬头不能为空")
    private String invoiceTitle;

    /**
     * 金额（不含税）
     */
    @NotNull(message = "金额不能为空")
    private BigDecimal amount;

    /**
     * 税额
     */
    private BigDecimal taxAmount;

    /**
     * 价税合计
     */
    private BigDecimal totalAmount;

    /**
     * 开票日期
     */
    @NotNull(message = "开票日期不能为空")
    private LocalDate invoiceDate;

    /**
     * 销方名称
     */
    private String sellerName;

    /**
     * 销方税号
     */
    private String sellerTaxNo;

    /**
     * 销方地址电话
     */
    private String sellerAddress;

    /**
     * 销方开户行及账号
     */
    private String sellerBank;

    /**
     * 购方名称
     */
    private String buyerName;

    /**
     * 购方税号
     */
    private String buyerTaxNo;

    /**
     * 购方地址电话
     */
    private String buyerAddress;

    /**
     * 购方开户行及账号
     */
    private String buyerBank;

    /**
     * 校验码
     */
    private String checkCode;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 备注
     */
    private String remark;
}
