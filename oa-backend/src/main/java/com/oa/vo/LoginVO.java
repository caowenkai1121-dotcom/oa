package com.oa.vo;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 登录响应VO
 */
@Data
public class LoginVO {
    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String avatar;
    private Integer userType;
    private Long deptId;
    private String deptName;
    private Set<String> permissions;
    private Set<String> roles;
    private List<MenuVO> menus;
}
