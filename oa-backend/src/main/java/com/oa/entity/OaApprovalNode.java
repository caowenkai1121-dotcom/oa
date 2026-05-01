package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批节点实体
 */
@Data
@TableName("oa_approval_node")
public class OaApprovalNode implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 节点标识（前端LogicFlow生成的节点ID，用于条件分支匹配）
     */
    private String nodeId;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 节点类型：1审批 2抄送 3条件分支 4并行网关
     */
    private Integer nodeType;

    /**
     * 节点模式：1单人审批 2会签 3或签 4依次审批 5抄送
     */
    private Integer nodeMode;

    /**
     * 通过条件：ALL全部通过 ANY任意通过 PERCENT百分比
     */
    private String passCondition;

    /**
     * 通过百分比
     */
    private Integer passPercent;

    /**
     * 审批人类型：1指定人员 2部门负责人 3角色
     */
    private Integer approverType;

    /**
     * 审批人ID列表(JSON)
     */
    private String approverIds;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 超时时间(小时)
     */
    private Integer timeoutHours;

    /**
     * 超时动作：0无动作 1自动通过 2自动拒绝 3转交上级
     */
    private Integer timeoutAction;

    /**
     * 是否自动通过
     */
    private Integer autoPass;

    /**
     * 自动审批：0否 1申请人为审批人自动通过 2发起人为审批人自动跳过
     */
    private Integer autoApprove;

    /**
     * 条件表达式JSON
     */
    private String conditionExpr;

    /**
     * 汇聚方式：1全部完成汇聚 2任一完成汇聚（用于并行网关）
     */
    private Integer joinType;

    /**
     * 分支条件列表JSON（用于条件分支）
     */
    private String branchConditions;

    /**
     * 节点位置X坐标
     */
    private Integer positionX;

    /**
     * 节点位置Y坐标
     */
    private Integer positionY;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
