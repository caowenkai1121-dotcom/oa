package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审批流程实体
 */
@Data
@TableName("oa_approval_flow")
public class OaApprovalFlow implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 流程名称
     */
    private String flowName;

    /**
     * 审批类型ID
     */
    private Long typeId;

    /**
     * 描述
     */
    private String description;

    /**
     * 流程配置JSON
     */
    private String flowConfig;

    /**
     * 表单配置JSON
     */
    private String formConfig;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 状态：0禁用 1启用
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
