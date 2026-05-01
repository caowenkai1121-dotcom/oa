package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批详情VO
 */
@Data
public class ApprovalDetailVO {

    private Long id;

    /**
     * 业务类型
     */
    private String businessType;

    private String businessTypeText;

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
     * 紧急程度
     */
    private Integer urgentLevel;

    private String urgentLevelText;

    /**
     * 流程状态
     */
    private Integer status;

    private String statusText;

    /**
     * 表单数据
     */
    private String formData;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 当前节点
     */
    private Integer currentNode;

    /**
     * 当前节点名称列表
     */
    private String currentNodeNames;

    /**
     * 当前审批人列表
     */
    private List<ApproverInfo> currentApprovers;

    /**
     * 流程时间线
     */
    private List<ApprovalTimelineVO> timeline;

    /**
     * 当前用户是否可操作
     */
    private Boolean canApprove;

    /**
     * 当前用户的任务ID
     */
    private Long currentTaskId;

    /**
     * 可执行的操作列表
     */
    private List<Integer> availableActions;

    @Data
    public static class ApproverInfo {
        private Long userId;
        private String userName;
        private Integer taskStatus;
        private String taskStatusText;
    }
}
