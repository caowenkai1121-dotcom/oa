package com.oa.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 流程定义VO
 */
@Data
public class ProcessDefinitionVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 流程定义ID
     */
    private String id;

    /**
     * 流程定义Key
     */
    private String key;

    /**
     * 流程定义名称
     */
    private String name;

    /**
     * 流程定义版本
     */
    private Integer version;

    /**
     * 部署ID
     */
    private String deploymentId;

    /**
     * 流程定义描述
     */
    private String description;

    /**
     * 是否挂起
     */
    private Boolean suspended;

    /**
     * 部署时间
     */
    private Date deploymentTime;

    /**
     * 流程图XML
     */
    private String bpmnXml;

    /**
     * 流程类型（业务分类）
     */
    private String category;
}
