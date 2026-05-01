package com.oa.controller;

import com.oa.common.Result;
import com.oa.service.SysPermissionService;
import com.oa.vo.MenuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限控制器
 */
@RestController
@RequestMapping("/permission")
public class SysPermissionController {

    @Autowired
    private SysPermissionService permissionService;

    /**
     * 获取菜单树
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:permission')")
    public Result<List<MenuVO>> getMenuTree() {
        List<MenuVO> tree = permissionService.getMenuTree();
        return Result.success(tree);
    }

    /**
     * 根据角色获取权限ID列表
     */
    @GetMapping("/role/{roleId}")
    public Result<List<Long>> getPermissionIdsByRoleId(@PathVariable Long roleId) {
        List<Long> ids = permissionService.getPermissionIdsByRoleId(roleId);
        return Result.success(ids);
    }
}
