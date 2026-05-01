package com.oa.entity.form;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单模板实体
 */
@Data
@TableName("oa_form_template")
public class OaFormTemplate implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 表单名称
     */
    private String formName;

    /**
     * 表单编码
     */
    private String formCode;

    /**
     * 图标
     */
    private String icon;

    /**
     * 描述
     */
    private String description;

    /**
     * 表单配置JSON（包含组件布局等）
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

    /**
     * 当前版本号
     */
    private Integer version;

    /**
     * 状态：0草稿 1已发布 2已停用
     */
    private Integer status;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 是否系统表单：0否 1是
     */
    private Integer isSystem;

    /**
     * 表单类型：1普通表单 2流程表单
     */
    private Integer formType;

    /**
     * 提交提示语
     */
    private String submitTip;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人ID
     */
    private Long createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
