package com.oa.service;

import com.oa.dto.LoginDTO;
import com.oa.dto.RegisterDTO;
import com.oa.vo.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 注册
     */
    void register(RegisterDTO dto);

    /**
     * 获取用户信息
     */
    LoginVO getUserInfo(Long userId);

    /**
     * 获取用户菜单
     */
    LoginVO getMenus(Long userId);
}
