package com.oa.vo.form;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 表单分类VO
 */
@Data
public class FormCategoryVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    private String categoryName;

    private String categoryCode;

    private String icon;

    private Integer sort;

    private Integer status;

    private String remark;

    private LocalDateTime createTime;

    /**
     * 子分类
     */
    private List<FormCategoryVO> children;

    /**
     * 表单数量
     */
    private Integer formCount;
}
