package com.oa.vo;

import lombok.Data;

import java.util.List;

/**
 * 部门树VO
 */
@Data
public class DeptVO {
    private Long id;
    private Long parentId;
    private String deptName;
    private String deptCode;
    private Long leaderId;
    private String leaderName;
    private String phone;
    private String email;
    private Integer sort;
    private Integer status;
    private String remark;
    private List<DeptVO> children;
}
