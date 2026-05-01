package com.oa.vo;

import lombok.Data;

import java.util.List;

/**
 * 菜单VO
 */
@Data
public class MenuVO {
    private Long id;
    private Long parentId;
    private String permissionName;
    private String permissionCode;
    private Integer permissionType;
    private String path;
    private String component;
    private String icon;
    private Integer sort;
    private List<MenuVO> children;
}
