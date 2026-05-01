package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 腾讯会议VO
 */
@Data
public class TencentMeetingVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 会议唯一ID
     */
    private String meetingId;

    /**
     * 会议号
     */
    private String meetingCode;

    /**
     * 会议主题
     */
    private String subject;

    /**
     * 会议链接
     */
    private String joinUrl;

    /**
     * 会议密码
     */
    private String password;

    /**
     * 主持人链接
     */
    private String hostUrl;

    /**
     * 开始时间 (毫秒时间戳)
     */
    private Long startTime;

    /**
     * 结束时间 (毫秒时间戳)
     */
    private Long endTime;

    /**
     * 会议状态: 1-未开始, 2-进行中, 3-已结束, 4-已取消
     */
    private Integer status;

    /**
     * 会议状态文本
     */
    private String statusText;
}
