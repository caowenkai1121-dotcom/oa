package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务实体
 */
@Data
@TableName("oa_task")
public class OaTask implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务标题
     */
    private String title;

    /**
     * 任务内容
     */
    private String content;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 负责人ID
     */
    private Long assigneeId;

    /**
     * 参与人ID列表(JSON)
     */
    private String participantIds;

    /**
     * 优先级：1低 2中 3高 4紧急
     */
    private Integer priority;

    /**
     * 状态：0待开始 1进行中 2已完成 3已取消
     */
    private Integer status;

    /**
     * 进度(%)
     */
    private Integer progress;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 截止日期
     */
    private LocalDate dueDate;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 附件列表(JSON)
     */
    private String attachments;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
