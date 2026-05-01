package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 审批流程DTO
 */
@Data
public class ApprovalFlowDTO {

    private Long id;

    @NotBlank(message = "流程名称不能为空")
    private String flowName;

    @NotNull(message = "审批类型不能为空")
    private Long typeId;

    private String description;

    /**
     * 流程配置JSON
     */
    private String flowConfig;

    /**
     * 表单配置JSON
     */
    private String formConfig;

    private Integer status;

    /**
     * 节点列表（用于前端提交）
     */
    private List<NodeConfig> nodes;

    @Data
    public static class NodeConfig {
        private String id;
        private String name;
        private Integer nodeMode;
        private Integer nodeType;
        private Integer approverType;
        private List<Long> approverIds;
        private String passCondition;
        private Integer passPercent;
        private Integer sort;
        private Integer timeoutHours;
        private Integer timeoutAction;
        private Integer autoApprove;
        /**
         * 条件表达式（用于条件分支节点）
         */
        private String conditionExpr;
        /**
         * 汇聚方式（用于并行网关节点）
         */
        private Integer joinType;
    }
}
