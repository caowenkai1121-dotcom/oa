package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 加班申请DTO
 */
@Data
public class OvertimeApplyDTO {

    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 加班类型：1工作日加班 2周末加班 3节假日加班
     */
    @NotNull(message = "加班类型不能为空")
    private Integer overtimeType;

    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /**
     * 加班时长(小时)
     */
    @NotNull(message = "加班时长不能为空")
    private BigDecimal duration;

    /**
     * 加班原因
     */
    @NotNull(message = "加班原因不能为空")
    private String reason;

    /**
     * 补偿方式：1调休 2加班费
     */
    private Integer compensateType;

    /**
     * 紧急程度
     */
    private Integer urgentLevel;

    /**
     * 是否直接提交
     */
    private Boolean submitNow = true;
}
