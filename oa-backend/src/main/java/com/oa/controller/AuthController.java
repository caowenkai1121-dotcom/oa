package com.oa.controller;

import com.oa.common.Result;
import com.oa.dto.LoginDTO;
import com.oa.dto.RegisterDTO;
import com.oa.security.LoginUser;
import com.oa.service.AuthService;
import com.oa.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success("登录成功", vo);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success("注册申请已提交，请等待管理员审核");
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<LoginVO> getUserInfo(@AuthenticationPrincipal LoginUser loginUser) {
        LoginVO vo = authService.getUserInfo(loginUser.getUserId());
        return Result.success(vo);
    }

    /**
     * 获取用户菜单
     */
    @GetMapping("/menus")
    public Result<LoginVO> getMenus(@AuthenticationPrincipal LoginUser loginUser) {
        LoginVO vo = authService.getMenus(loginUser.getUserId());
        return Result.success(vo);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<?> logout() {
        return Result.success("退出成功");
    }

    /**
     * 生成密码hash（开发测试用）
     * 注意：生产环境应删除此接口
     */
    @GetMapping("/gen-password")
    public Result<String> genPassword(@RequestParam String password) {
        return Result.success(passwordEncoder.encode(password));
    }
}
