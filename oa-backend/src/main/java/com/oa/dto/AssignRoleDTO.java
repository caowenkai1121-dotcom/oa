package com.oa.dto;

import lombok.Data;

import java.util.List;

/**
 * 分配角色请求
 */
@Data
public class AssignRoleDTO {
    private Long userId;
    private List<Long> roleIds;
}
