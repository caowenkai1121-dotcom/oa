package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 离职申请实体
 */
@Data
@TableName("oa_hr_resign_apply")
public class OaHrResignApply implements Serializable {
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
     * 部门ID
     */
    private Long deptId;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 岗位ID
     */
    private Long positionId;

    /**
     * 岗位名称
     */
    private String positionName;

    /**
     * 入职日期
     */
    private LocalDate entryDate;

    /**
     * 离职类型：1主动离职 2被动离职 3合同到期 4试用期不通过
     */
    private Integer resignType;

    /**
     * 离职原因
     */
    private String resignReason;

    /**
     * 期望离职日期
     */
    private LocalDate expectedLeaveDate;

    /**
     * 实际离职日期
     */
    private LocalDate actualLeaveDate;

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
     * 状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回 6已离职
     */
    private Integer status;

    /**
     * 直属领导ID
     */
    private Long leaderId;

    /**
     * 直属领导姓名
     */
    private String leaderName;

    /**
     * 直属领导意见
     */
    private String leaderOpinion;

    /**
     * 直属领导审批时间
     */
    private LocalDateTime leaderTime;

    /**
     * 交接状态：0未开始 1进行中 2已完成
     */
    private Integer handoverStatus;

    /**
     * 交接确认人ID
     */
    private Long handoverConfirmId;

    /**
     * 交接确认人姓名
     */
    private String handoverConfirmName;

    /**
     * 交接确认时间
     */
    private LocalDateTime handoverConfirmTime;

    /**
     * 财务确认状态：0未确认 1已确认
     */
    private Integer financeStatus;

    /**
     * 财务确认人ID
     */
    private Long financeId;

    /**
     * 财务确认人姓名
     */
    private String financeName;

    /**
     * 财务意见
     */
    private String financeOpinion;

    /**
     * 财务确认时间
     */
    private LocalDateTime financeTime;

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

    /**
     * 账号是否禁用：0否 1是
     */
    private Integer accountDisabled;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
