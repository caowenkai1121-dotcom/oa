package com.oa.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 流程实例VO
 */
@Data
public class ProcessInstanceVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 流程实例ID
     */
    private String id;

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
     * 发起人ID
     */
    private Long startUserId;

    /**
     * 发起人姓名
     */
    private String startUserName;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 流程状态：0进行中 1已结束 2已挂起
     */
    private Integer status;

    /**
     * 流程状态文本
     */
    private String statusText;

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
     * 流程变量
     */
    private Map<String, Object> variables;

    /**
     * 当前节点名称
     */
    private String currentNodeName;

    /**
     * 当前审批人
     */
    private List<ApproverInfo> currentApprovers;

    @Data
    public static class ApproverInfo implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long userId;
        private String userName;
        private String nodeName;
    }
}
