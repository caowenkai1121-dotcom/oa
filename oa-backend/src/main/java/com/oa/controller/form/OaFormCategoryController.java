package com.oa.controller.form;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.form.FormCategoryDTO;
import com.oa.service.form.OaFormCategoryService;
import com.oa.vo.form.FormCategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 表单分类控制器
 */
@RestController
@RequestMapping("/form/category")
public class OaFormCategoryController {

    @Autowired
    private OaFormCategoryService categoryService;

    /**
     * 获取分类树形结构
     */
    @GetMapping("/tree")
    public Result<List<FormCategoryVO>> getCategoryTree() {
        return Result.success(categoryService.getCategoryTree());
    }

    /**
     * 获取所有分类列表
     */
    @GetMapping("/list")
    public Result<List<FormCategoryVO>> getAllCategories() {
        return Result.success(categoryService.getAllCategories());
    }

    /**
     * 创建分类
     */
    @PostMapping
    public Result<Void> createCategory(@RequestBody @Valid FormCategoryDTO dto) {
        categoryService.createCategory(dto);
        return Result.success();
    }

    /**
     * 更新分类
     */
    @PutMapping
    public Result<Void> updateCategory(@RequestBody @Valid FormCategoryDTO dto) {
        categoryService.updateCategory(dto);
        return Result.success();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }

    /**
     * 更新分类状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        categoryService.updateStatus(id, status);
        return Result.success();
    }
}
