package com.oa.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务VO
 */
@Data
public class TaskVO {

    private Long id;

    private String title;

    private String content;

    private Long creatorId;

    private String creatorName;

    private Long assigneeId;

    private String assigneeName;

    private String participantIds;

    private String participantNames;

    private Integer priority;

    private String priorityText;

    private Integer status;

    private String statusText;

    private Integer progress;

    private LocalDate startDate;

    private LocalDate dueDate;

    private LocalDateTime completeTime;

    private String attachments;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
