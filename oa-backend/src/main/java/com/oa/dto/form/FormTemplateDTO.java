package com.oa.dto.form;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 表单模板DTO
 */
@Data
public class FormTemplateDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    @NotBlank(message = "表单名称不能为空")
    private String formName;

    private String formCode;

    private String icon;

    private String description;

    /**
     * 表单配置JSON
     */
    private String formConfig;

    /**
     * 表单数据结构JSON Schema
     */
    private String formSchema;

    /**
     * 打印模板HTML
     */
    private String printTemplate;

    /**
     * 关联审批流程ID
     */
    private Long flowId;

    private Integer sort;

    /**
     * 表单类型：1普通表单 2流程表单
     */
    private Integer formType;

    private String submitTip;

    private String remark;

    /**
     * 权限配置列表
     */
    private String permissionConfig;
}
