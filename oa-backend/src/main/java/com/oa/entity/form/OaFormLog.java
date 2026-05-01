package com.oa.entity.form;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单操作日志实体
 */
@Data
@TableName("oa_form_log")
public class OaFormLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 实例ID
     */
    private Long instanceId;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 操作类型：1创建 2编辑 3提交 4撤回 5审批 6删除 7导出 8打印
     */
    private Integer operateType;

    /**
     * 操作描述
     */
    private String operateDesc;

    /**
     * 操作前数据JSON
     */
    private String beforeData;

    /**
     * 操作后数据JSON
     */
    private String afterData;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * IP地址
     */
    private String ip;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
