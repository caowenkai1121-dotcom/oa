package com.oa.service.form;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.form.FormCategoryDTO;
import com.oa.entity.form.OaFormCategory;
import com.oa.vo.form.FormCategoryVO;

import java.util.List;

/**
 * 表单分类服务接口
 */
public interface OaFormCategoryService extends IService<OaFormCategory> {

    /**
     * 获取分类树形结构
     */
    List<FormCategoryVO> getCategoryTree();

    /**
     * 获取所有分类列表
     */
    List<FormCategoryVO> getAllCategories();

    /**
     * 创建分类
     */
    void createCategory(FormCategoryDTO dto);

    /**
     * 更新分类
     */
    void updateCategory(FormCategoryDTO dto);

    /**
     * 删除分类
     */
    void deleteCategory(Long id);

    /**
     * 更新分类状态
     */
    void updateStatus(Long id, Integer status);
}
