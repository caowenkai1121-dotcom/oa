package com.oa.vo.form;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 表单详情VO
 */
@Data
public class FormDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;

    // ============ 表单实例信息 ============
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

    // ============ 表单模板配置 ============
    private String formConfig;

    private String formSchema;

    private String printTemplate;

    private Long flowId;

    private String flowName;

    // ============ 附件列表 ============
    private List<FormAttachmentVO> attachments;

    // ============ 操作日志 ============
    private List<FormLogVO> logs;

    // ============ 审批记录 ============
    private List<ApprovalRecordVO> approvalRecords;

    /**
     * 附件VO
     */
    @Data
    public static class FormAttachmentVO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;

        private String fieldName;

        private String fileName;

        private String filePath;

        private Long fileSize;

        private String fileType;

        private Long uploadBy;

        private String uploadByName;

        private LocalDateTime uploadTime;
    }

    /**
     * 操作日志VO
     */
    @Data
    public static class FormLogVO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;

        private Integer operateType;

        private String operateTypeName;

        private String operateDesc;

        private Long operatorId;

        private String operatorName;

        private String ip;

        private LocalDateTime createTime;
    }

    /**
     * 审批记录VO
     */
    @Data
    public static class ApprovalRecordVO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;

        private String nodeName;

        private Integer action;

        private String actionName;

        private String opinion;

        private Long operatorId;

        private String operatorName;

        private LocalDateTime createTime;
    }
}
