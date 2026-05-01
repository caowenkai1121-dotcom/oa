package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会议实体
 */
@Data
@TableName("oa_meeting")
public class OaMeeting implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会议主题
     */
    private String title;

    /**
     * 会议内容/议程
     */
    private String content;

    /**
     * 组织者ID
     */
    private Long organizerId;

    /**
     * 组织者姓名
     */
    private String organizerName;

    /**
     * 会议地点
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
     * 附件列表(JSON)
     */
    private String attachments;

    /**
     * 会议纪要
     */
    private String minutes;

    /**
     * 状态：0待开始 1进行中 2已结束 3已取消
     */
    private Integer status;

    /**
     * 是否线上会议：0线下 1线上
     */
    private Integer isOnline;

    /**
     * 会议平台：tencent/dingtalk/zoom/feishu
     */
    private String platform;

    /**
     * 会议ID（第三方平台）
     */
    private String meetingId;

    /**
     * 会议号
     */
    private String meetingCode;

    /**
     * 会议链接
     */
    private String meetingLink;

    /**
     * 会议密码
     */
    private String meetingPassword;

    /**
     * 外部参会人（邮箱列表，逗号分隔）
     */
    private String externalAttendees;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
