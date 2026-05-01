package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 转正申请实体
 */
@Data
@TableName("oa_hr_regular_apply")
public class OaHrRegularApply implements Serializable {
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
     * 试用期开始日期
     */
    private LocalDate probationStartDate;

    /**
     * 试用期结束日期
     */
    private LocalDate probationEndDate;

    /**
     * 试用期(月)
     */
    private Integer probationMonths;

    /**
     * 申请转正日期
     */
    private LocalDate regularDate;

    /**
     * 试用期工作总结
     */
    private String workSummary;

    /**
     * 工作成果
     */
    private String achievements;

    /**
     * 自我评价
     */
    private String selfEvaluation;

    /**
     * 改进方向
     */
    private String improvements;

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
     * 直属领导ID
     */
    private Long leaderId;

    /**
     * 直属领导姓名
     */
    private String leaderName;

    /**
     * 领导评价
     */
    private String leaderEvaluation;

    /**
     * 领导评分(1-100)
     */
    private Integer leaderScore;

    /**
     * 领导意见
     */
    private String leaderOpinion;

    /**
     * 领导评价时间
     */
    private LocalDateTime leaderTime;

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
