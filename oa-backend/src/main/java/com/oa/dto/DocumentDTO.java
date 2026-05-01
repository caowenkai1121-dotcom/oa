package com.oa.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公文DTO
 */
@Data
public class DocumentDTO {

    private Long id;

    private String title;

    private Integer docType;

    private Integer urgentLevel;

    private String content;

    private String attachments;

    private Long deptId;

    private Integer scopeType;

    private String scopeIds;

    private LocalDateTime expireTime;
}
