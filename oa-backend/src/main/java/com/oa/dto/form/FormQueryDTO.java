package com.oa.dto.form;

import lombok.Data;

import java.io.Serializable;

/**
 * 表单查询DTO
 */
@Data
public class FormQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 当前页
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 表单单号
     */
    private String formNo;

    /**
     * 标题
     */
    private String title;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 状态：0草稿 1待审批 2审批中 3已通过 4已拒绝 5已撤回
     */
    private Integer status;

    /**
     * 是否紧急
     */
    private Integer isUrgent;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

    /**
     * 关键字（标题/单号/申请人）
     */
    private String keyword;
}
