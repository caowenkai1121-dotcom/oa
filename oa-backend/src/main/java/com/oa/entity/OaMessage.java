package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息通知实体
 */
@Data
@TableName("oa_message")
public class OaMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 接收人ID
     */
    private Long userId;

    /**
     * 消息类型 1-系统消息 2-审批提醒 3-会议提醒 4-任务提醒 5-公文提醒
     */
    private Integer msgType;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 关联业务ID
     */
    private Long bizId;

    /**
     * 关联业务类型
     */
    private String bizType;

    /**
     * 是否已读 0-未读 1-已读
     */
    private Integer isRead;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 发送人ID
     */
    private Long senderId;

    /**
     * 发送人姓名
     */
    private String senderName;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 删除标记
     */
    @TableLogic
    private Integer deleted;
}
