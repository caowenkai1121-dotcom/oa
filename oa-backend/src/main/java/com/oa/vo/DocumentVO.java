package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公文VO
 */
@Data
public class DocumentVO {

    private Long id;

    private String docNo;

    private String title;

    private Integer docType;

    private String docTypeText;

    private Integer urgentLevel;

    private String urgentLevelText;

    private String content;

    private String attachments;

    private Long authorId;

    private String authorName;

    private Long deptId;

    private String deptName;

    private Integer scopeType;

    private String scopeTypeText;

    private String scopeIds;

    private Integer status;

    private String statusText;

    private LocalDateTime publishTime;

    private LocalDateTime expireTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;
}
