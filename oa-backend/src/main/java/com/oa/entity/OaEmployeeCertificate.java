package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工证件实体
 */
@Data
@TableName("oa_employee_certificate")
public class OaEmployeeCertificate implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 员工ID
     */
    private Long userId;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件名称
     */
    private String certificateName;

    /**
     * 证件编号
     */
    private String certificateNo;

    /**
     * 发证日期
     */
    private LocalDate issueDate;

    /**
     * 有效期至
     */
    private LocalDate expireDate;

    /**
     * 发证机关
     */
    private String issueOrg;

    /**
     * 证件附件
     */
    private String attachment;

    /**
     * 状态：1有效 2即将过期 3已过期
     */
    private Integer status;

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
