package com.oa.vo.form;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单实例VO
 */
@Data
public class FormInstanceVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long templateId;

    private String templateName;

    private String templateCode;

    private Long categoryId;

    private String categoryName;

    private String formNo;

    private String title;

    private Long applicantId;

    private String applicantName;

    private Long deptId;

    private String deptName;

    private String formData;

    private Integer status;

    private String statusName;

    private Long approvalRecordId;

    private Integer version;

    private Integer isUrgent;

    private LocalDateTime submitTime;

    private LocalDateTime completeTime;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    // 表单模板配置（用于详情页解析表单数据）
    private String formConfig;

    private String formSchema;

    private String printTemplate;

    private Long flowId;

    private String flowName;
}
