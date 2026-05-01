package com.oa.entity.form;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单版本实体
 */
@Data
@TableName("oa_form_version")
public class OaFormVersion implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 版本号
     */
    private Integer version;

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
     * 变更说明
     */
    private String changeLog;

    /**
     * 发布人ID
     */
    private Long publishBy;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 状态：1启用 0禁用
     */
    private Integer status;
}
