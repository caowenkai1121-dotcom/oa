package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批时间线VO
 */
@Data
public class ApprovalTimelineVO {

    /**
     * 节点ID
     */
    private Long nodeId;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 节点状态：0待处理 1处理中 2已完成 3已跳过
     */
    private Integer nodeStatus;

    private String nodeStatusText;

    /**
     * 节点模式：1单人审批 2会签 3或签 4依次审批 5抄送
     */
    private Integer nodeMode;

    private String nodeModeText;

    /**
     * 审批人列表
     */
    private List<ApproverDetail> approvers;

    /**
     * 排序
     */
    private Integer sort;

    @Data
    public static class ApproverDetail {
        private Long userId;
        private String userName;
        private String avatar;
        private Integer taskStatus;
        private String taskStatusText;
        private Integer action;
        private String actionText;
        private String opinion;
        private LocalDateTime finishTime;
        private Long delegateFromId;
        private String delegateFromName;
        private Long delegateToId;
        private String delegateToName;
    }
}
