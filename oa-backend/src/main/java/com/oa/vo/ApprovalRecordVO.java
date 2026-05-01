package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批记录VO
 */
@Data
public class ApprovalRecordVO {

    /**
     * 记录ID
     */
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

    private String flowName;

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
     * 部门名称
     */
    private String deptName;

    /**
     * 紧急程度
     */
    private Integer urgentLevel;

    private String urgentLevelText;

    /**
     * 状态
     */
    private Integer status;

    private String statusText;

    /**
     * 当前节点
     */
    private Integer currentNode;

    private String currentNodeName;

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
     * 更新时间
     */
    private LocalDateTime updateTime;
}
