package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息VO
 */
@Data
public class MessageVO {

    private Long id;

    private Long userId;

    private Integer msgType;

    private String msgTypeText;

    private String title;

    private String content;

    private Long bizId;

    private String bizType;

    private Integer isRead;

    private String isReadText;

    private LocalDateTime readTime;

    private Long senderId;

    private String senderName;

    private LocalDateTime createTime;
}
