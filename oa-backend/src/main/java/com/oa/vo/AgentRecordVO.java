package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 代理记录VO
 */
@Data
public class AgentRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private Integer businessType;
    private String businessTypeText;
    private Long originalApproverId;
    private String originalApproverName;
    private Long proxyApproverId;
    private String proxyApproverName;
    private Integer action;
    private String actionText;
    private String proxyTime;
    private Long recordId;
}
