package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 培训实体
 */
@Data
@TableName("oa_training")
public class OaTraining {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 培训主题
     */
    private String title;

    /**
     * 培训内容
     */
    private String content;

    /**
     * 讲师
     */
    private String lecturer;

    /**
     * 培训地点
     */
    private String location;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 培训状态 0-待开始 1-进行中 2-已结束 3-已取消
     */
    private Integer status;

    /**
     * 附件
     */
    private String attachments;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
