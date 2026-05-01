package com.oa.entity.form;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单权限配置实体
 */
@Data
@TableName("oa_form_permission")
public class OaFormPermission implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 权限类型：1可发起 2可管理 3可查看
     */
    private Integer permissionType;

    /**
     * 对象类型：1全员 2部门 3角色 4指定人员
     */
    private Integer targetType;

    /**
     * 对象ID（部门ID/角色ID/用户ID）
     */
    private Long targetId;

    /**
     * 创建人ID
     */
    private Long createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
