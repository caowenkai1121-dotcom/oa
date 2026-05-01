package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 操作日志VO
 */
@Data
public class OperationLogVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String module;
    private String moduleText;
    private String operationType;
    private String operationTypeText;
    private String title;
    private Long operatorId;
    private String operatorUsername;
    private String operatorName;
    private String ipAddress;
    private String location;
    private String browser;
    private String os;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private String responseResult;
    private Integer status;
    private String statusText;
    private String errorMsg;
    private Long duration;
    private String createTime;
}
