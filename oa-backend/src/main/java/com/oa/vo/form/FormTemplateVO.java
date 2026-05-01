package com.oa.vo.form;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单模板VO
 */
@Data
public class FormTemplateVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long categoryId;

    private String categoryName;

    private String formName;

    private String formCode;

    private String icon;

    private String description;

    private String formConfig;

    private String formSchema;

    private String printTemplate;

    private Long flowId;

    private String flowName;

    private Integer version;

    private Integer status;

    private Integer sort;

    private Integer isSystem;

    private Integer formType;

    private String submitTip;

    private String remark;

    private Long createBy;

    private String createByName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
