package com.oa.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入职申请VO
 */
@Data
public class HrEntryApplyVO {
    private Long id;

    private Long applicantId;

    private String applicantName;

    private Integer gender;

    private String genderText;

    private LocalDate birthDate;

    private String idCard;

    private String phone;

    private String email;

    private Long deptId;

    private String deptName;

    private Long positionId;

    private String positionName;

    private LocalDate entryDate;

    private Integer probationMonths;

    private BigDecimal salary;

    private String education;

    private String school;

    private String major;

    private Integer workYears;

    private String emergencyContact;

    private String emergencyPhone;

    private String address;

    private String bankName;

    private String bankAccount;

    private String resumeAttachment;

    private String otherAttachment;

    private String remark;

    private Long flowId;

    private Integer status;

    private String statusText;

    private Long createdUserId;

    private Long recordId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
