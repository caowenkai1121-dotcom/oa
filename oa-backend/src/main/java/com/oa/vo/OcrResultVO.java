package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * OCR识别结果VO
 */
@Data
public class OcrResultVO {

    /**
     * 是否识别成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 文件保存路径
     */
    private String filePath;

    /**
     * 发票号码
     */
    private String invoiceNo;

    /**
     * 发票代码
     */
    private String invoiceCode;

    /**
     * 发票类型 1-增值税专用发票 2-增值税普通发票 3-电子发票
     */
    private Integer invoiceType;

    /**
     * 发票抬头/购方名称
     */
    private String invoiceTitle;

    /**
     * 金额（不含税）
     */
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
     * 发票类型名称
     */
    private String invoiceTypeName;

    /**
     * 开票日期字符串（格式：YYYY-MM-DD）
     */
    private String invoiceDateStr;
}
