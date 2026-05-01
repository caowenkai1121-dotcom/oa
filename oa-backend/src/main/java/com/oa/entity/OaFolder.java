package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件夹实体
 */
@Data
@TableName("oa_folder")
public class OaFolder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文件夹名称
     */
    private String folderName;

    /**
     * 父文件夹ID
     */
    private Long parentId;

    /**
     * 所有者ID
     */
    private Long ownerId;

    /**
     * 是否公开
     */
    private Integer isPublic;

    /**
     * 权限
     */
    private Integer permission;

    /**
     * 共享人ID列表
     */
    private String shareIds;

    /**
     * 排序
     */
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
