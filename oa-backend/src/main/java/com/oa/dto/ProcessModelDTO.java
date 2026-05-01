package com.oa.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 流程模型DTO
 */
@Data
public class ProcessModelDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 流程定义Key
     */
    private String key;

    /**
     * 流程定义名称
     */
    private String name;

    /**
     * 流程描述
     */
    private String description;

    /**
     * 流程类型
     */
    private String category;

    /**
     * BPMN XML内容
     */
    private String bpmnXml;

    /**
     * 流程节点配置
     */
    private List<NodeConfig> nodes;

    /**
     * 表单配置
     */
    private String formConfig;

    @Data
    public static class NodeConfig implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 节点ID
         */
        private String id;

        /**
         * 节点名称
         */
        private String name;

        /**
         * 节点类型：startEvent开始 endEvent结束 userTask用户任务 serviceTask服务任务
         */
        private String type;

        /**
         * 审批人类型：1指定人员 2部门负责人 3角色 4发起人自己 5表单字段
         */
        private Integer assigneeType;

        /**
         * 审批人ID列表
         */
        private List<Long> assigneeIds;

        /**
         * 会签类型：1或签(一人通过即可) 2会签(所有人通过)
         */
        private Integer multiInstanceType;

        /**
         * 条件表达式
         */
        private String conditionExpression;

        /**
         * 监听器配置
         */
        private String listenerConfig;
    }
}
