package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入职申请实体
 */
@Data
@TableName("oa_hr_entry_apply")
public class OaHrEntryApply implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请人ID（人事发起时有值）
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 性别：0未知 1男 2女
     */
    private Integer gender;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 入职部门ID
     */
    private Long deptId;

    /**
     * 入职部门名称
     */
    private String deptName;

    /**
     * 入职岗位ID
     */
    private Long positionId;

    /**
     * 入职岗位名称
     */
    private String positionName;

    /**
     * 入职日期
     */
    private LocalDate entryDate;

    /**
     * 试用期(月)
     */
    private Integer probationMonths;

    /**
     * 薪资
     */
    private BigDecimal salary;

    /**
     * 学历
     */
    private String education;

    /**
     * 毕业院校
     */
    private String school;

    /**
     * 专业
     */
    private String major;

    /**
     * 工作年限
     */
    private Integer workYears;

    /**
     * 紧急联系人
     */
    private String emergencyContact;

    /**
     * 紧急联系电话
     */
    private String emergencyPhone;

    /**
     * 居住地址
     */
    private String address;

    /**
     * 开户银行
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 简历附件
     */
    private String resumeAttachment;

    /**
     * 其他附件
     */
    private String otherAttachment;

    /**
     * 备注
     */
    private String remark;

    /**
     * 审批流程ID
     */
    private Long flowId;

    /**
     * 状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回
     */
    private Integer status;

    /**
     * 入职后创建的用户ID
     */
    private Long createdUserId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
