package com.oa.service.form.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.form.FormCategoryDTO;
import com.oa.entity.form.OaFormCategory;
import com.oa.exception.BusinessException;
import com.oa.mapper.form.OaFormCategoryMapper;
import com.oa.service.form.OaFormCategoryService;
import com.oa.utils.RequestUtils;
import com.oa.vo.form.FormCategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 表单分类服务实现
 */
@Service
public class OaFormCategoryServiceImpl extends ServiceImpl<OaFormCategoryMapper, OaFormCategory> implements OaFormCategoryService {

    @Override
    public List<FormCategoryVO> getCategoryTree() {
        List<OaFormCategory> categories = baseMapper.selectListWithFormCount();
        List<FormCategoryVO> voList = categories.stream().map(c -> {
            FormCategoryVO vo = new FormCategoryVO();
            BeanUtils.copyProperties(c, vo);
            return vo;
        }).collect(Collectors.toList());

        // 构建树形结构
        return buildTree(voList, 0L);
    }

    @Override
    public List<FormCategoryVO> getAllCategories() {
        LambdaQueryWrapper<OaFormCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFormCategory::getDeleted, 0)
               .orderByAsc(OaFormCategory::getSort);
        List<OaFormCategory> categories = list(wrapper);

        return categories.stream().map(c -> {
            FormCategoryVO vo = new FormCategoryVO();
            BeanUtils.copyProperties(c, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCategory(FormCategoryDTO dto) {
        OaFormCategory category = new OaFormCategory();
        BeanUtils.copyProperties(dto, category);
        category.setParentId(dto.getParentId() != null ? dto.getParentId() : 0L);
        category.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        category.setCreateBy(RequestUtils.getCurrentUserId());
        save(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(FormCategoryDTO dto) {
        OaFormCategory category = getById(dto.getId());
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        BeanUtils.copyProperties(dto, category);
        updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        // 检查是否有子分类
        int childCount = baseMapper.countByParentId(id);
        if (childCount > 0) {
            throw new BusinessException("存在子分类，无法删除");
        }

        // 检查是否有关联的表单模板
        LambdaQueryWrapper<OaFormCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFormCategory::getId, id);
        remove(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        OaFormCategory category = getById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        category.setStatus(status);
        updateById(category);
    }

    /**
     * 构建树形结构
     */
    private List<FormCategoryVO> buildTree(List<FormCategoryVO> list, Long parentId) {
        List<FormCategoryVO> tree = new ArrayList<>();
        for (FormCategoryVO vo : list) {
            if (parentId.equals(vo.getParentId())) {
                vo.setChildren(buildTree(list, vo.getId()));
                tree.add(vo);
            }
        }
        return tree;
    }
}
