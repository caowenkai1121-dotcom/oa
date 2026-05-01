package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.PageDTO;
import com.oa.dto.RoleDTO;
import com.oa.entity.SysRole;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.vo.RoleVO;

import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 分页查询角色
     */
    Page<RoleVO> pageList(PageDTO dto);

    /**
     * 获取所有角色
     */
    List<RoleVO> listAll();

    /**
     * 根据ID获取角色
     */
    RoleVO getRoleById(Long id);

    /**
     * 新增角色
     */
    void addRole(RoleDTO dto);

    /**
     * 更新角色
     */
    void updateRole(RoleDTO dto);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 更新状态
     */
    void updateStatus(Long id, Integer status);
}
