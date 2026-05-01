package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 入职申请DTO
 */
@Data
public class HrEntryApplyDTO {
    /**
     * ID（更新时必填）
     */
    private Long id;

    /**
     * 申请人姓名
     */
    @NotBlank(message = "申请人姓名不能为空")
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
    @NotBlank(message = "手机号不能为空")
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 入职部门ID
     */
    @NotNull(message = "入职部门不能为空")
    private Long deptId;

    /**
     * 入职岗位ID
     */
    @NotNull(message = "入职岗位不能为空")
    private Long positionId;

    /**
     * 入职岗位名称
     */
    private String positionName;

    /**
     * 入职日期
     */
    @NotNull(message = "入职日期不能为空")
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
     * 是否立即提交
     */
    private Boolean submitNow;
}
