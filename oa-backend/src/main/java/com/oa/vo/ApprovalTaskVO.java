package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批任务VO
 */
@Data
public class ApprovalTaskVO {

    private Long id;

    /**
     * 任务ID（用于审批操作）
     */
    private Long taskId;

    /**
     * 审批记录ID
     */
    private Long recordId;

    /**
     * 节点ID
     */
    private Long nodeId;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 当前节点名称（用于显示）
     */
    private String currentNodeName;

    /**
     * 任务状态：0待处理 1已处理 2已转交 3已取消
     */
    private Integer taskStatus;

    /**
     * 是否可以审批
     */
    private Boolean canApprove;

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
     * 申请部门名称
     */
    private String deptName;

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
     * 申请时间
     */
    private LocalDateTime createTime;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 当前审批人列表
     */
    private java.util.List<ApproverInfo> currentApprovers;

    @Data
    public static class ApproverInfo {
        private Long userId;
        private String userName;
        private Integer taskStatus;
    }
}
