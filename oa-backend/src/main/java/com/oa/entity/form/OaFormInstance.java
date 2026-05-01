package com.oa.entity.form;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单实例实体（填报表单）
 */
@Data
@TableName("oa_form_instance")
public class OaFormInstance implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 表单单号
     */
    private String formNo;

    /**
     * 表单标题
     */
    private String title;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 申请部门ID
     */
    private Long deptId;

    /**
     * 申请部门名称
     */
    private String deptName;

    /**
     * 表单数据JSON
     */
    private String formData;

    /**
     * 状态：0草稿 1待审批 2审批中 3已通过 4已拒绝 5已撤回
     */
    private Integer status;

    /**
     * 关联审批记录ID
     */
    private Long approvalRecordId;

    /**
     * 表单版本
     */
    private Integer version;

    /**
     * 是否紧急：0否 1是
     */
    private Integer isUrgent;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    // ============ 非数据库字段 ============

    /**
     * 模板名称（关联查询）
     */
    @TableField(exist = false)
    private String templateName;

    /**
     * 模板编码
     */
    @TableField(exist = false)
    private String templateCode;

    /**
     * 分类ID
     */
    @TableField(exist = false)
    private Long categoryId;

    /**
     * 分类名称
     */
    @TableField(exist = false)
    private String categoryName;
}
