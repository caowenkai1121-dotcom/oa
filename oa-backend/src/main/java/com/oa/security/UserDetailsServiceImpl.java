package com.oa.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.entity.SysUser;
import com.oa.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * 用户详情服务实现
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getDeleted, 0));

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 构建登录用户信息
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setRealName(user.getRealName());
        loginUser.setAvatar(user.getAvatar());
        loginUser.setUserType(user.getUserType());
        loginUser.setDeptId(user.getDeptId());
        loginUser.setStatus(user.getStatus());

        // 查询用户权限
        Set<String> permissions = userMapper.selectPermissionsByUserId(user.getId());
        loginUser.setPermissions(permissions != null ? permissions : new HashSet<>());

        // 查询用户角色
        Set<String> roles = userMapper.selectRolesByUserId(user.getId());
        loginUser.setRoles(roles != null ? roles : new HashSet<>());

        return loginUser;
    }
}
