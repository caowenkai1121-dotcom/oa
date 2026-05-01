package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 培训DTO
 */
@Data
public class TrainingDTO {

    private Long id;

    @NotBlank(message = "培训主题不能为空")
    private String title;

    private String content;

    @NotBlank(message = "讲师不能为空")
    private String lecturer;

    private String location;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private String attachments;

    /**
     * 参训人员ID列表
     */
    private List<Long> participantIds;
}
