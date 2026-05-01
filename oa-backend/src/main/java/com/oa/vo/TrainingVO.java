package com.oa.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 培训VO
 */
@Data
public class TrainingVO {

    private Long id;

    private String title;

    private String content;

    private String lecturer;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer status;

    private String statusText;

    private String attachments;

    private Long createBy;

    private String createByName;

    private LocalDateTime createTime;

    /**
     * 参训人员列表
     */
    private List<ParticipantVO> participants;

    @Data
    public static class ParticipantVO {
        private Long id;
        private Long userId;
        private String userName;
        private Integer signStatus;
        private String signStatusText;
        private LocalDateTime signTime;
    }
}
