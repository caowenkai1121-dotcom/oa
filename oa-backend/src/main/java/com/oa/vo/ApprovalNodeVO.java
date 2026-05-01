package com.oa.vo;

import lombok.Data;

import java.util.List;

/**
 * 审批节点VO
 */
@Data
public class ApprovalNodeVO {

    private Long id;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 节点类型：1审批 2抄送
     */
    private Integer nodeType;

    /**
     * 节点模式：1单人审批 2会签 3或签 4依次审批 5抄送
     */
    private Integer nodeMode;

    private String nodeModeText;

    /**
     * 通过条件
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

    private String approverTypeText;

    /**
     * 审批人ID列表
     */
    private List<Long> approverIds;

    /**
     * 审批人姓名列表
     */
    private List<String> approverNames;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 超时时间(小时)
     */
    private Integer timeoutHours;

    /**
     * 超时动作
     */
    private Integer timeoutAction;

    /**
     * 自动审批
     */
    private Integer autoApprove;
}
