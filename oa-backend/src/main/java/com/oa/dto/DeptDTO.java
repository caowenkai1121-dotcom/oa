package com.oa.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 部门请求
 */
@Data
public class DeptDTO {
    private Long id;

    @NotBlank(message = "部门名称不能为空")
    private String deptName;

    private Long parentId;
    private String deptCode;
    private Long leaderId;
    private String phone;
    private String email;
    private Integer sort;
    private Integer status;
    private String remark;
}
