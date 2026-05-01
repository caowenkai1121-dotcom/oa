package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 请假申请DTO
 */
@Data
public class LeaveApplyDTO {

    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 请假类型：1事假 2病假 3年假 4婚假 5产假 6陪产假 7丧假 8其他
     */
    @NotNull(message = "请假类型不能为空")
    private Integer leaveType;

    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startDate;

    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endDate;

    /**
     * 请假时长(天)
     */
    @NotNull(message = "请假时长不能为空")
    private BigDecimal duration;

    /**
     * 请假原因
     */
    @NotNull(message = "请假原因不能为空")
    private String reason;

    /**
     * 附件
     */
    private String attachment;

    /**
     * 紧急程度
     */
    private Integer urgentLevel;

    /**
     * 是否直接提交（false则保存为草稿）
     */
    private Boolean submitNow = true;
}
