package com.oa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.PageDTO;
import com.oa.dto.RoleDTO;
import com.oa.entity.SysRole;
import com.oa.exception.BusinessException;
import com.oa.mapper.SysRoleMapper;
import com.oa.service.SysRoleService;
import com.oa.vo.RoleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Override
    public Page<RoleVO> pageList(PageDTO dto) {
        Page<SysRole> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getDeleted, 0);

        if (StrUtil.isNotBlank(dto.getKeyword())) {
            wrapper.and(w -> w.like(SysRole::getRoleName, dto.getKeyword())
                    .or().like(SysRole::getRoleCode, dto.getKeyword()));
        }

        if (dto.getStatus() != null) {
            wrapper.eq(SysRole::getStatus, dto.getStatus());
        }

        wrapper.orderByAsc(SysRole::getSort);

        Page<SysRole> rolePage = baseMapper.selectPage(page, wrapper);

        // 转换
        Page<RoleVO> voPage = new Page<>(rolePage.getCurrent(), rolePage.getSize(), rolePage.getTotal());
        List<RoleVO> voList = rolePage.getRecords().stream().map(role -> {
            RoleVO vo = BeanUtil.copyProperties(role, RoleVO.class);

            // 获取权限ID列表
            List<Long> permissionIds = baseMapper.selectPermissionIdsByRoleId(role.getId());
            vo.setPermissionIds(permissionIds);

            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public List<RoleVO> listAll() {
        List<SysRole> roles = baseMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getDeleted, 0)
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort));

        return roles.stream().map(role -> BeanUtil.copyProperties(role, RoleVO.class))
                .collect(Collectors.toList());
    }

    @Override
    public RoleVO getRoleById(Long id) {
        SysRole role = baseMapper.selectById(id);
        if (role == null || role.getDeleted() == 1) {
            throw new BusinessException("角色不存在");
        }

        RoleVO vo = BeanUtil.copyProperties(role, RoleVO.class);

        // 获取权限ID列表
        List<Long> permissionIds = baseMapper.selectPermissionIdsByRoleId(id);
        vo.setPermissionIds(permissionIds);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(RoleDTO dto) {
        // 检查角色编码是否存在
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, dto.getRoleCode()));
        if (count > 0) {
            throw new BusinessException("角色编码已存在");
        }

        SysRole role = BeanUtil.copyProperties(dto, SysRole.class);
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        baseMapper.insert(role);

        // 分配权限
        if (dto.getPermissionIds() != null && !dto.getPermissionIds().isEmpty()) {
            baseMapper.insertRolePermissions(role.getId(), dto.getPermissionIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(RoleDTO dto) {
        SysRole role = baseMapper.selectById(dto.getId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        // 检查角色编码是否重复
        if (!role.getRoleCode().equals(dto.getRoleCode())) {
            Long count = baseMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleCode, dto.getRoleCode())
                    .ne(SysRole::getId, dto.getId()));
            if (count > 0) {
                throw new BusinessException("角色编码已存在");
            }
        }

        BeanUtil.copyProperties(dto, role);
        baseMapper.updateById(role);

        // 更新权限
        baseMapper.deleteRolePermissions(dto.getId());
        if (dto.getPermissionIds() != null && !dto.getPermissionIds().isEmpty()) {
            baseMapper.insertRolePermissions(dto.getId(), dto.getPermissionIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = baseMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        // 不能删除系统角色
        if ("SUPER_ADMIN".equals(role.getRoleCode())) {
            throw new BusinessException("不能删除系统超级管理员角色");
        }

        // 检查是否有用户使用该角色
        Long userCount = baseMapper.countUsersByRoleId(id);
        if (userCount > 0) {
            throw new BusinessException("该角色已被用户使用，无法删除");
        }

        // 使用 MyBatis-Plus 的 deleteById 方法进行逻辑删除
        baseMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysRole role = baseMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        role.setStatus(status);
        baseMapper.updateById(role);
    }
}
