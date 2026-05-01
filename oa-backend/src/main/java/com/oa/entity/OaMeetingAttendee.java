package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会议参会人实体
 */
@Data
@TableName("oa_meeting_attendee")
public class OaMeetingAttendee implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会议ID
     */
    private Long meetingId;

    /**
     * 参会人ID
     */
    private Long userId;

    /**
     * 参会人姓名
     */
    private String userName;

    /**
     * 是否必须参加
     */
    private Integer isRequired;

    /**
     * 状态：0待确认 1已确认参加 2已拒绝
     */
    private Integer status;

    /**
     * 签到时间
     */
    private LocalDateTime signTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
