package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批任务实体
 */
@Data
@TableName("oa_approval_task")
public class OaApprovalTask implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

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
     * 审批人ID
     */
    private Long userId;

    /**
     * 审批人姓名
     */
    private String userName;

    /**
     * 任务类型：1审批 2抄送 3加签
     */
    private Integer taskType;

    /**
     * 任务状态：0待处理 1已处理 2已转交 3已取消
     */
    private Integer taskStatus;

    /**
     * 操作：1同意 2拒绝 3退回 4转交 5加签 6评论
     */
    private Integer action;

    /**
     * 审批意见
     */
    private String opinion;

    /**
     * 转交来源用户ID
     */
    private Long delegateFromId;

    /**
     * 转交来源用户姓名
     */
    private String delegateFromName;

    /**
     * 排序（依次审批时使用）
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;
}
