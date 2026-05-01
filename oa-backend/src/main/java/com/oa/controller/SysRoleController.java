package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.PageDTO;
import com.oa.dto.RoleDTO;
import com.oa.service.SysRoleService;
import com.oa.vo.RoleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 角色控制器
 */
@RestController
@RequestMapping("/role")
public class SysRoleController {

    @Autowired
    private SysRoleService roleService;

    /**
     * 分页查询角色
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<?> pageList(PageDTO dto) {
        Page<RoleVO> page = roleService.pageList(dto);
        return Result.success(page.getRecords(), page.getTotal());
    }

    /**
     * 获取所有角色
     */
    @GetMapping("/list")
    public Result<List<RoleVO>> listAll() {
        List<RoleVO> list = roleService.listAll();
        return Result.success(list);
    }

    /**
     * 根据ID获取角色
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<RoleVO> getRoleById(@PathVariable Long id) {
        RoleVO vo = roleService.getRoleById(id);
        return Result.success(vo);
    }

    /**
     * 新增角色
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:role')")
    public Result<?> addRole(@Valid @RequestBody RoleDTO dto) {
        roleService.addRole(dto);
        return Result.success("新增成功");
    }

    /**
     * 更新角色
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:role')")
    public Result<?> updateRole(@Valid @RequestBody RoleDTO dto) {
        roleService.updateRole(dto);
        return Result.success("更新成功");
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<?> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("删除成功");
    }

    /**
     * 更新状态
     */
    @PutMapping("/status/{id}")
    @PreAuthorize("hasAuthority('system:role')")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        roleService.updateStatus(id, status);
        return Result.success(status == 1 ? "启用成功" : "禁用成功");
    }
}
