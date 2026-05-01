package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 补卡VO
 */
@Data
public class SupplementVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String attendanceDate;
    private Integer type;
    private String typeText;
    private String supplementTime;
    private String reason;
    private Long approveId;
    private String approveName;
    private Integer status;
    private String statusText;
    private String approveOpinion;
    private String createTime;
}
