package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批流转日志实体
 */
@Data
@TableName("oa_approval_log")
public class OaApprovalLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 审批记录ID
     */
    private Long recordId;

    /**
     * 审批节点ID
     */
    private Long nodeId;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 来源节点ID
     */
    private Long fromNodeId;

    /**
     * 目标节点ID
     */
    private Long toNodeId;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 转交来源用户ID
     */
    private Long delegateFromId;

    /**
     * 转交目标用户ID
     */
    private Long delegateToId;

    /**
     * 转交目标用户姓名
     */
    private String delegateToName;

    /**
     * 操作：1同意 2拒绝 3退回 4转交 5加签 6评论 7提交 8撤回
     */
    private Integer action;

    /**
     * 审批意见
     */
    private String opinion;

    /**
     * 额外数据JSON
     */
    private String extraData;

    /**
     * 附件
     */
    private String attachment;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
