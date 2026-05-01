package com.oa.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会议DTO
 */
@Data
public class MeetingDTO {

    private Long id;

    private String title;

    private String content;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    /**
     * 参会人ID列表
     */
    private List<Long> attendeeIds;

    /**
     * 是否必须参加(全局设置)
     */
    private Integer isRequired;

    private String attachments;

    /**
     * 是否线上会议：0线下 1线上
     */
    private Integer isOnline;

    /**
     * 会议平台：tencent/dingtalk/zoom/feishu
     */
    private String platform;

    /**
     * 外部参会人（邮箱列表，逗号分隔）
     */
    private String externalAttendees;

    /**
     * 会议ID（第三方平台，更新时使用）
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
}
