package com.oa.dto.form;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 表单分类DTO
 */
@Data
public class FormCategoryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    @NotBlank(message = "分类名称不能为空")
    private String categoryName;

    private String categoryCode;

    private String icon;

    private Integer sort;

    private Integer status;

    private String remark;
}
