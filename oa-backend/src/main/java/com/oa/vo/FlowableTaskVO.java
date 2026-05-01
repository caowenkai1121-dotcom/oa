package com.oa.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Flowable任务VO
 */
@Data
public class FlowableTaskVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private String id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 流程实例ID
     */
    private String processInstanceId;

    /**
     * 流程定义ID
     */
    private String processDefinitionId;

    /**
     * 流程定义Key
     */
    private String processDefinitionKey;

    /**
     * 流程定义名称
     */
    private String processDefinitionName;

    /**
     * 业务Key
     */
    private String businessKey;

    /**
     * 任务分配人
     */
    private String assignee;

    /**
     * 任务分配人姓名
     */
    private String assigneeName;

    /**
     * 任务所有者
     */
    private String owner;

    /**
     * 任务创建时间
     */
    private Date createTime;

    /**
     * 任务完成时间
     */
    private Date endTime;

    /**
     * 任务状态：0待办 1已办 2已转交
     */
    private Integer taskStatus;

    /**
     * 任务状态文本
     */
    private String taskStatusText;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 业务类型文本
     */
    private String businessTypeText;

    /**
     * 申请标题
     */
    private String title;

    /**
     * 申请内容
     */
    private String content;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 申请部门
     */
    private String deptName;

    /**
     * 紧急程度
     */
    private Integer urgentLevel;

    /**
     * 紧急程度文本
     */
    private String urgentLevelText;

    /**
     * 审批意见
     */
    private String opinion;

    /**
     * 流程变量
     */
    private Map<String, Object> variables;

    /**
     * 表单数据
     */
    private String formData;

    /**
     * 当前节点名称
     */
    private String currentNodeName;

    /**
     * 当前审批人列表
     */
    private List<ApproverInfo> currentApprovers;

    /**
     * 是否可审批
     */
    private Boolean canApprove;

    /**
     * 可执行的操作列表
     */
    private List<String> availableActions;

    /**
     * 流程状态：0待提交 1审批中 2已通过 3已拒绝 4已撤回
     */
    private Integer processStatus;

    /**
     * 流程状态文本
     */
    private String processStatusText;

    @Data
    public static class ApproverInfo implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long userId;
        private String userName;
    }
}
