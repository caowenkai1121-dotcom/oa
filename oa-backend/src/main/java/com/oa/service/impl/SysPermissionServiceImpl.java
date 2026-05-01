package com.oa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.SysPermission;
import com.oa.mapper.SysPermissionMapper;
import com.oa.service.SysPermissionService;
import com.oa.vo.MenuVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    @Override
    public List<MenuVO> getMenuTree() {
        // 查询所有菜单
        List<SysPermission> permissions = baseMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getDeleted, 0)
                .eq(SysPermission::getStatus, 1)
                .orderByAsc(SysPermission::getSort));

        // 转换为VO
        List<MenuVO> voList = permissions.stream()
                .map(p -> BeanUtil.copyProperties(p, MenuVO.class))
                .collect(Collectors.toList());

        // 构建树形结构
        return buildTree(voList, 0L);
    }

    /**
     * 构建树形结构
     */
    private List<MenuVO> buildTree(List<MenuVO> list, Long parentId) {
        List<MenuVO> tree = new ArrayList<>();
        for (MenuVO vo : list) {
            if (parentId.equals(vo.getParentId())) {
                vo.setChildren(buildTree(list, vo.getId()));
                tree.add(vo);
            }
        }
        return tree;
    }

    @Override
    public List<MenuVO> getUserMenus(Long userId) {
        // 查询用户权限
        List<Long> permissionIds = baseMapper.selectPermissionIdsByUserId(userId);

        if (permissionIds == null || permissionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询权限详情
        List<SysPermission> permissions = baseMapper.selectBatchIds(permissionIds);

        // 过滤出菜单类型
        List<MenuVO> menuList = permissions.stream()
                .filter(p -> p.getPermissionType() == 1 && p.getStatus() == 1 && p.getVisible() == 1)
                .sorted((a, b) -> a.getSort().compareTo(b.getSort()))
                .map(p -> BeanUtil.copyProperties(p, MenuVO.class))
                .collect(Collectors.toList());

        // 构建树形结构
        return buildTree(menuList, 0L);
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        return baseMapper.selectPermissionIdsByRoleId(roleId);
    }
}
