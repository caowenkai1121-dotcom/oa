package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会议VO
 */
@Data
public class MeetingVO {

    private Long id;

    private String title;

    private String content;

    private Long organizerId;

    private String organizerName;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String attachments;

    private String minutes;

    private Integer status;

    private String statusText;

    private LocalDateTime createTime;

    private List<AttendeeVO> attendees;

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
     * 外部参会人
     */
    private String externalAttendees;

    @Data
    public static class AttendeeVO {
        private Long id;
        private Long userId;
        private String userName;
        private Integer isRequired;
        private Integer status;
        private String statusText;
        private LocalDateTime signTime;
    }
}
