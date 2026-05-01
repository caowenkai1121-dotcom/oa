package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发票VO
 */
@Data
public class InvoiceVO {

    private Long id;

    private String invoiceNo;

    private String invoiceCode;

    private Integer invoiceType;

    private String invoiceTypeName;

    private String invoiceTitle;

    private BigDecimal amount;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private LocalDate invoiceDate;

    private String sellerName;

    private String sellerTaxNo;

    private String sellerAddress;

    private String sellerBank;

    private String buyerName;

    private String buyerTaxNo;

    private String buyerAddress;

    private String buyerBank;

    private String checkCode;

    private String province;

    private String city;

    private String attachment;

    private String filePath;

    private Integer ocrStatus;

    private String ocrStatusText;

    private LocalDateTime ocrTime;

    private String ocrError;

    private Integer status;

    private String statusText;

    private String remark;

    private Long uploadBy;

    private String uploadByName;

    private Long auditBy;

    private String auditByName;

    private LocalDateTime auditTime;

    private String auditRemark;

    private LocalDateTime createTime;
}
