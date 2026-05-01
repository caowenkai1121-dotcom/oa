package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 代理人设置VO
 */
@Data
public class AgentSettingVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String userName;
    private String startDate;
    private String endDate;
    private String scope;
    private String reason;
    private String createTime;
    private Integer proxyCount;
}
