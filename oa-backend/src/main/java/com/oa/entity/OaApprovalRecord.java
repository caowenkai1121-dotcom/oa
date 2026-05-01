package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批记录实体
 */
@Data
@TableName("oa_approval_record")
public class OaApprovalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务类型：LEAVE/OVERTIME/TRAVEL/EXPENSE/PURCHASE
     */
    private String businessType;

    /**
     * 业务ID
     */
    private Long businessId;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 流程名称
     */
    private String flowName;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 申请部门ID
     */
    private Long deptId;

    /**
     * 申请部门名称
     */
    private String deptName;

    /**
     * 申请标题
     */
    private String title;

    /**
     * 申请内容
     */
    private String content;

    /**
     * 紧急程度：1普通 2紧急 3非常紧急
     */
    private Integer urgentLevel;

    /**
     * 状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回 5已退回
     */
    private Integer status;

    /**
     * 当前审批节点
     */
    private Integer currentNode;

    /**
     * 当前节点ID列表(JSON)
     */
    private String currentNodeIds;

    /**
     * 表单数据JSON
     */
    private String formData;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
