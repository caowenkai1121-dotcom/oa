package com.oa.dto;

import lombok.Data;

/**
 * 发票查询DTO
 */
@Data
public class InvoiceQueryDTO {

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 发票类型
     */
    private Integer invoiceType;

    /**
     * 发票号码（模糊搜索）
     */
    private String invoiceNo;

    /**
     * 发票代码（模糊搜索）
     */
    private String invoiceCode;

    /**
     * 销方名称（模糊搜索）
     */
    private String sellerName;

    /**
     * 购方名称（模糊搜索）
     */
    private String buyerName;

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 最小金额
     */
    private String minAmount;

    /**
     * 最大金额
     */
    private String maxAmount;
}
