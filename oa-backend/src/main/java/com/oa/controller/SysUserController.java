package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.AssignRoleDTO;
import com.oa.dto.ChangePasswordDTO;
import com.oa.dto.PageDTO;
import com.oa.dto.UserDTO;
import com.oa.security.LoginUser;
import com.oa.service.SysUserService;
import com.oa.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class SysUserController {

    @Autowired
    private SysUserService userService;

    /**
     * 分页查询用户
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<?> pageList(PageDTO dto) {
        Page<UserVO> page = userService.pageList(dto);
        return Result.success(page.getRecords(), page.getTotal());
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO vo = userService.getUserById(id);
        return Result.success(vo);
    }

    /**
     * 新增用户
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:user')")
    public Result<?> addUser(@Valid @RequestBody UserDTO dto) {
        userService.addUser(dto);
        return Result.success("新增成功");
    }

    /**
     * 更新用户
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:user')")
    public Result<?> updateUser(@Valid @RequestBody UserDTO dto) {
        userService.updateUser(dto);
        return Result.success("更新成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功");
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<?> changePassword(@AuthenticationPrincipal LoginUser loginUser,
                                    @Valid @RequestBody ChangePasswordDTO dto) {
        userService.changePassword(loginUser.getUserId(), dto);
        return Result.success("密码修改成功");
    }

    /**
     * 重置密码
     */
    @PutMapping("/reset-password/{id}")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<?> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为123456");
    }

    /**
     * 分配角色
     */
    @PostMapping("/assign-role")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<?> assignRole(@RequestBody AssignRoleDTO dto) {
        userService.assignRole(dto);
        return Result.success("分配成功");
    }

    /**
     * 更新状态
     */
    @PutMapping("/status/{id}")
    @PreAuthorize("hasAuthority('system:user')")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success(status == 1 ? "启用成功" : "禁用成功");
    }

    /**
     * 获取用户列表（不分页）
     */
    @GetMapping("/list")
    public Result<?> getUserList() {
        return Result.success(userService.getUserList());
    }
}
