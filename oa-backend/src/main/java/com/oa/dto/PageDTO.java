package com.oa.dto;

import lombok.Data;

/**
 * 查询参数
 */
@Data
public class PageDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private Integer status;
    private Long deptId;
    private String startDate;
    private String endDate;
}
