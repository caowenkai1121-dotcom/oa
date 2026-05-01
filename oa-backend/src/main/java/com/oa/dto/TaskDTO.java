package com.oa.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 任务DTO
 */
@Data
public class TaskDTO {

    private Long id;

    private String title;

    private String content;

    private Long assigneeId;

    private String participantIds;

    private Integer priority;

    private Integer status;

    private Integer progress;

    private LocalDate startDate;

    private LocalDate dueDate;

    private String attachments;
}
