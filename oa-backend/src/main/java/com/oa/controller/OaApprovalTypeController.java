package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.entity.OaApprovalType;
import com.oa.service.OaApprovalTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批类型控制器
 */
@RestController
@RequestMapping("/approval/type")
public class OaApprovalTypeController {

    @Autowired
    private OaApprovalTypeService typeService;

    /**
     * 获取类型列表（分页）
     */
    @GetMapping("/list")
    public Result<Page<OaApprovalType>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<OaApprovalType> page = new Page<>(pageNum, pageSize);
        return Result.success(typeService.pageList(page, keyword, status));
    }

    /**
     * 获取所有启用的类型（下拉选择用）
     */
    @GetMapping("/enabled")
    public Result<List<OaApprovalType>> listEnabled() {
        return Result.success(typeService.listEnabled());
    }

    /**
     * 获取类型详情
     */
    @GetMapping("/{id}")
    public Result<OaApprovalType> getDetail(@PathVariable Long id) {
        return Result.success(typeService.getById(id));
    }

    /**
     * 新增类型
     */
    @PostMapping
    public Result<Void> create(@RequestBody OaApprovalType type) {
        typeService.createType(type);
        return Result.success();
    }

    /**
     * 更新类型
     */
    @PutMapping
    public Result<Void> update(@RequestBody OaApprovalType type) {
        typeService.updateType(type);
        return Result.success();
    }

    /**
     * 删除类型
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        typeService.deleteType(id);
        return Result.success();
    }

    /**
     * 启用/禁用类型
     */
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        typeService.updateStatus(id, status);
        return Result.success();
    }
}
