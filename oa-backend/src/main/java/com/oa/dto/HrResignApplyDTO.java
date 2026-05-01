package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * 离职申请DTO
 */
@Data
public class HrResignApplyDTO {
    /**
     * ID（更新时必填）
     */
    private Long id;

    /**
     * 离职类型：1主动离职 2被动离职 3合同到期 4试用期不通过
     */
    @NotNull(message = "离职类型不能为空")
    private Integer resignType;

    /**
     * 离职原因
     */
    @NotNull(message = "离职原因不能为空")
    private String resignReason;

    /**
     * 期望离职日期
     */
    @NotNull(message = "期望离职日期不能为空")
    private LocalDate expectedLeaveDate;

    /**
     * 工作交接说明
     */
    private String workHandover;

    /**
     * 附件
     */
    private String attachment;

    /**
     * 审批流程ID
     */
    private Long flowId;

    /**
     * 是否立即提交
     */
    private Boolean submitNow;

    /**
     * 交接清单（可选）
     */
    private List<HandoverItemDTO> handoverItems;

    /**
     * 交接项DTO
     */
    @Data
    public static class HandoverItemDTO {
        /**
         * 交接类型：1工作事项 2文档资料 3资产设备 4账号权限 5钥匙门禁 6其他
         */
        private Integer itemType;

        /**
         * 交接项名称
         */
        private String itemName;

        /**
         * 交接内容描述
         */
        private String itemContent;

        /**
         * 接收人ID
         */
        private Long receiverId;

        /**
         * 备注
         */
        private String remark;
    }
}
