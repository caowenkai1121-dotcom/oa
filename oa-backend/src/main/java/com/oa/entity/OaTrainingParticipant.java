package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 培训参与者实体
 */
@Data
@TableName("oa_training_participant")
public class OaTrainingParticipant {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 培训ID
     */
    private Long trainingId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 签到状态 0-未签到 1-已签到
     */
    private Integer signStatus;

    /**
     * 签到时间
     */
    private LocalDateTime signTime;
}
