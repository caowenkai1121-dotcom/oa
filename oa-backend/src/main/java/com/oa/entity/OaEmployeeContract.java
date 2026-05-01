package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工合同实体
 */
@Data
@TableName("oa_employee_contract")
public class OaEmployeeContract implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 员工ID
     */
    private Long userId;

    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 合同类型：1固定期限 2无固定期限 3以完成一定工作为期限
     */
    private Integer contractType;

    /**
     * 合同开始日期
     */
    private LocalDate startDate;

    /**
     * 合同结束日期
     */
    private LocalDate endDate;

    /**
     * 签订日期
     */
    private LocalDate signDate;

    /**
     * 试用期月数
     */
    private Integer probationMonths;

    /**
     * 试用期结束日期
     */
    private LocalDate probationEndDate;

    /**
     * 合同状态：1生效中 2已到期 3已解除
     */
    private Integer contractStatus;

    /**
     * 解除日期
     */
    private LocalDate terminateDate;

    /**
     * 解除原因
     */
    private String terminateReason;

    /**
     * 合同附件
     */
    private String attachment;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
