package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会议室实体
 */
@Data
@TableName("oa_meeting_room")
public class OaMeetingRoom implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会议室名称
     */
    private String roomName;

    /**
     * 会议室编码
     */
    private String roomCode;

    /**
     * 位置
     */
    private String location;

    /**
     * 容纳人数
     */
    private Integer capacity;

    /**
     * 设备设施JSON
     */
    private String facilities;

    /**
     * 状态：0禁用 1启用
     */
    private Integer status;

    /**
     * 管理员ID
     */
    private Long managerId;

    /**
     * 管理员姓名
     */
    private String managerName;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
