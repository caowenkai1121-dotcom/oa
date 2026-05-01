package com.oa.dto.form;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 表单实例DTO
 */
@Data
public class FormInstanceDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "模板ID不能为空")
    private Long templateId;

    private String title;

    /**
     * 表单数据JSON
     */
    private String formData;

    /**
     * 是否紧急
     */
    private Integer isUrgent;

    private String remark;

    /**
     * 操作类型：1保存草稿 2提交
     */
    private Integer operateType;
}
