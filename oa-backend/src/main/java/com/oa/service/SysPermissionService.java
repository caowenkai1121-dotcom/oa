package com.oa.service;

import com.oa.dto.PageDTO;
import com.oa.entity.SysPermission;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.vo.MenuVO;

import java.util.List;

/**
 * 权限服务接口
 */
public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 获取菜单树
     */
    List<MenuVO> getMenuTree();

    /**
     * 获取用户菜单
     */
    List<MenuVO> getUserMenus(Long userId);

    /**
     * 根据角色获取权限ID列表
     */
    List<Long> getPermissionIdsByRoleId(Long roleId);
}
