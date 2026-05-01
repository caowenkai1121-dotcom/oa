package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.AssignRoleDTO;
import com.oa.dto.ChangePasswordDTO;
import com.oa.dto.PageDTO;
import com.oa.dto.UserDTO;
import com.oa.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.vo.UserVO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 分页查询用户
     */
    Page<UserVO> pageList(PageDTO dto);

    /**
     * 根据ID获取用户
     */
    UserVO getUserById(Long id);

    /**
     * 新增用户
     */
    void addUser(UserDTO dto);

    /**
     * 更新用户
     */
    void updateUser(UserDTO dto);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 修改密码
     */
    void changePassword(Long userId, ChangePasswordDTO dto);

    /**
     * 重置密码
     */
    void resetPassword(Long id);

    /**
     * 分配角色
     */
    void assignRole(AssignRoleDTO dto);

    /**
     * 更新状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取用户列表（不分页）
     */
    List<UserVO> getUserList();
}
