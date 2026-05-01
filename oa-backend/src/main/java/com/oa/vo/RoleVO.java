package com.oa.vo;

import lombok.Data;

import java.util.List;

/**
 * 角色VO
 */
@Data
public class RoleVO {
    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private Integer status;
    private Integer sort;
    private String createTime;
    private List<Long> permissionIds;
}
