package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 调动申请实体
 */
@Data
@TableName("oa_hr_transfer_apply")
public class OaHrTransferApply implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 调动类型：1部门调动 2岗位调动 3部门+岗位调动 4晋升 5降职
     */
    private Integer transferType;

    /**
     * 原部门ID
     */
    private Long originalDeptId;

    /**
     * 原部门名称
     */
    private String originalDeptName;

    /**
     * 原岗位ID
     */
    private Long originalPositionId;

    /**
     * 原岗位名称
     */
    private String originalPositionName;

    /**
     * 原薪资
     */
    private BigDecimal originalSalary;

    /**
     * 目标部门ID
     */
    private Long targetDeptId;

    /**
     * 目标部门名称
     */
    private String targetDeptName;

    /**
     * 目标岗位ID
     */
    private Long targetPositionId;

    /**
     * 目标岗位名称
     */
    private String targetPositionName;

    /**
     * 目标薪资
     */
    private BigDecimal targetSalary;

    /**
     * 生效日期
     */
    private LocalDate effectiveDate;

    /**
     * 调动原因
     */
    private String transferReason;

    /**
     * 工作交接说明
     */
    private String workHandover;

    /**
     * 附件
     */
    private String attachment;

    /**
     * 审批流程ID
     */
    private Long flowId;

    /**
     * 状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回
     */
    private Integer status;

    /**
     * 原部门负责人ID
     */
    private Long originalDeptLeaderId;

    /**
     * 原部门负责人姓名
     */
    private String originalDeptLeaderName;

    /**
     * 原部门意见
     */
    private String originalDeptOpinion;

    /**
     * 原部门审批时间
     */
    private LocalDateTime originalDeptTime;

    /**
     * 目标部门负责人ID
     */
    private Long targetDeptLeaderId;

    /**
     * 目标部门负责人姓名
     */
    private String targetDeptLeaderName;

    /**
     * 目标部门意见
     */
    private String targetDeptOpinion;

    /**
     * 目标部门审批时间
     */
    private LocalDateTime targetDeptTime;

    /**
     * 人事确认人ID
     */
    private Long hrId;

    /**
     * 人事确认人姓名
     */
    private String hrName;

    /**
     * 人事意见
     */
    private String hrOpinion;

    /**
     * 人事确认时间
     */
    private LocalDateTime hrTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
