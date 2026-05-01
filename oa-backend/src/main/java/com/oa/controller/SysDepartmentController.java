package com.oa.controller;

import com.oa.common.Result;
import com.oa.dto.DeptDTO;
import com.oa.service.SysDepartmentService;
import com.oa.vo.DeptVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 部门控制器
 */
@RestController
@RequestMapping("/dept")
public class SysDepartmentController {

    @Autowired
    private SysDepartmentService departmentService;

    /**
     * 获取部门树
     */
    @GetMapping("/tree")
    public Result<List<DeptVO>> getDeptTree() {
        List<DeptVO> tree = departmentService.getDeptTree();
        return Result.success(tree);
    }

    /**
     * 获取部门列表（扁平列表）
     */
    @GetMapping("/list")
    public Result<List<DeptVO>> getDeptList() {
        List<DeptVO> list = departmentService.getDeptList();
        return Result.success(list);
    }

    /**
     * 根据ID获取部门
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept')")
    public Result<DeptVO> getDeptById(@PathVariable Long id) {
        DeptVO vo = departmentService.getDeptById(id);
        return Result.success(vo);
    }

    /**
     * 新增部门
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:dept')")
    public Result<?> addDept(@Valid @RequestBody DeptDTO dto) {
        departmentService.addDept(dto);
        return Result.success("新增成功");
    }

    /**
     * 更新部门
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:dept')")
    public Result<?> updateDept(@Valid @RequestBody DeptDTO dto) {
        departmentService.updateDept(dto);
        return Result.success("更新成功");
    }

    /**
     * 删除部门
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dept')")
    public Result<?> deleteDept(@PathVariable Long id) {
        departmentService.deleteDept(id);
        return Result.success("删除成功");
    }

    /**
     * 更新状态
     */
    @PutMapping("/status/{id}")
    @PreAuthorize("hasAuthority('system:dept')")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        departmentService.updateStatus(id, status);
        return Result.success(status == 1 ? "启用成功" : "禁用成功");
    }
}
