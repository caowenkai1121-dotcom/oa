package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 发票实体
 */
@Data
@TableName("oa_invoice")
public class OaInvoice {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 发票号码
     */
    private String invoiceNo;

    /**
     * 发票代码
     */
    private String invoiceCode;

    /**
     * 发票类型 1-增值税专用发票 2-增值税普通发票 3-电子发票 4-机动车发票 5-火车票 6-出租车票 7-定额发票
     */
    private Integer invoiceType;

    /**
     * 发票抬头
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
     * 附件路径
     */
    private String attachment;

    /**
     * 发票PDF文件路径
     */
    private String filePath;

    /**
     * OCR状态 0-未识别 1-识别成功 2-识别失败
     */
    private Integer ocrStatus;

    /**
     * OCR识别时间
     */
    private LocalDateTime ocrTime;

    /**
     * OCR错误信息
     */
    private String ocrError;

    /**
     * 状态 0-待审核 1-已审核 2-已归档
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 上传人ID
     */
    private Long uploadBy;

    /**
     * 上传人姓名
     */
    private String uploadByName;

    /**
     * 审核人ID
     */
    private Long auditBy;

    /**
     * 审核人姓名
     */
    private String auditByName;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核意见
     */
    private String auditRemark;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
