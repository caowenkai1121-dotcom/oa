package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 审批操作DTO
 */
@Data
public class ApprovalActionDTO {

    /**
     * 任务ID
     */
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    /**
     * 操作：1同意 2拒绝 3退回 4转交 5加签 6评论
     */
    @NotNull(message = "操作类型不能为空")
    private Integer action;

    /**
     * 审批意见
     */
    private String opinion;

    /**
     * 转交/加签目标用户ID
     */
    private Long delegateUserId;

    /**
     * 退回目标节点ID（退回时使用）
     */
    private Long backNodeId;

    /**
     * 加签用户ID列表（加签时使用）
     */
    private java.util.List<Long> addUserIds;

    /**
     * 附件
     */
    private String attachment;
}
