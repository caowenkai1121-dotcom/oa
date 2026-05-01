package com.oa.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 代理人设置DTO
 */
@Data
public class AgentSettingDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String startDate;
    private String endDate;
    private String scope;
    private List<Long> typeIds;
    private String reason;
}
