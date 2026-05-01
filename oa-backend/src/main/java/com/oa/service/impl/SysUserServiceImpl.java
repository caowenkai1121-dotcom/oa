package com.oa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.common.ResultCode;
import com.oa.dto.AssignRoleDTO;
import com.oa.dto.ChangePasswordDTO;
import com.oa.dto.PageDTO;
import com.oa.dto.UserDTO;
import com.oa.entity.SysDepartment;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.SysDepartmentMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.SysUserService;
import com.oa.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SysDepartmentMapper departmentMapper;

    @Override
    public Page<UserVO> pageList(PageDTO dto) {
        Page<SysUser> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);

        if (StrUtil.isNotBlank(dto.getKeyword())) {
            wrapper.and(w -> w.like(SysUser::getUsername, dto.getKeyword())
                    .or().like(SysUser::getRealName, dto.getKeyword())
                    .or().like(SysUser::getPhone, dto.getKeyword()));
        }

        if (dto.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, dto.getStatus());
        }

        if (dto.getDeptId() != null) {
            wrapper.eq(SysUser::getDeptId, dto.getDeptId());
        }

        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> userPage = baseMapper.selectPage(page, wrapper);

        // 转换
        Page<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<UserVO> voList = userPage.getRecords().stream().map(user -> {
            UserVO vo = BeanUtil.copyProperties(user, UserVO.class);

            // 获取部门名称
            if (user.getDeptId() != null) {
                SysDepartment dept = departmentMapper.selectById(user.getDeptId());
                if (dept != null) {
                    vo.setDeptName(dept.getDeptName());
                }
            }

            // 获取角色
            Set<String> roles = baseMapper.selectRolesByUserId(user.getId());
            vo.setRoleNames(new ArrayList<>(roles));

            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = baseMapper.selectById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new BusinessException(ResultCode.DATA_NOT_EXISTS);
        }

        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);

        // 获取部门名称
        if (user.getDeptId() != null) {
            SysDepartment dept = departmentMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(UserDTO dto) {
        // 检查用户名是否存在
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        SysUser user = BeanUtil.copyProperties(dto, SysUser.class);
        user.setPassword(passwordEncoder.encode(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        user.setUserType(dto.getUserType() != null ? dto.getUserType() : 1);

        baseMapper.insert(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserDTO dto) {
        SysUser user = baseMapper.selectById(dto.getId());
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXISTS);
        }

        // 检查用户名是否重复
        if (!user.getUsername().equals(dto.getUsername())) {
            Long count = baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, dto.getUsername())
                    .ne(SysUser::getId, dto.getId()));
            if (count > 0) {
                throw new BusinessException(ResultCode.USERNAME_EXISTS);
            }
        }

        BeanUtil.copyProperties(dto, user, "password");

        // 如果有新密码
        if (StrUtil.isNotBlank(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        baseMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXISTS);
        }

        // 不能删除超级管理员（ID=1）
        if (id == 1L) {
            throw new BusinessException("不能删除超级管理员账号");
        }

        // 删除用户角色关联
        baseMapper.deleteUserRole(id);

        // 使用 MyBatis-Plus 的 deleteById 方法进行逻辑删除
        baseMapper.deleteById(id);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        SysUser user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXISTS);
        }

        // 验证原密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        baseMapper.updateById(user);
    }

    @Override
    public void resetPassword(Long id) {
        SysUser user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXISTS);
        }

        user.setPassword(passwordEncoder.encode("123456"));
        baseMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRole(AssignRoleDTO dto) {
        // 删除原角色
        baseMapper.deleteUserRole(dto.getUserId());

        // 分配新角色
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            baseMapper.insertUserRole(dto.getUserId(), dto.getRoleIds());
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysUser user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXISTS);
        }

        user.setStatus(status);
        baseMapper.updateById(user);
    }

    @Override
    public List<UserVO> getUserList() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);
        wrapper.eq(SysUser::getStatus, 1);
        wrapper.orderByAsc(SysUser::getRealName);
        List<SysUser> users = baseMapper.selectList(wrapper);
        return users.stream().map(user -> {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setRealName(user.getRealName());
            vo.setUsername(user.getUsername());
            vo.setDeptId(user.getDeptId());
            return vo;
        }).collect(Collectors.toList());
    }
}
