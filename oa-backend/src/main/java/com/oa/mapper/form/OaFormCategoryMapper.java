package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.form.OaFormCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表单分类Mapper
 */
@Mapper
public interface OaFormCategoryMapper extends BaseMapper<OaFormCategory> {

    /**
     * 获取所有分类（包含表单数量）
     */
    @Select("SELECT c.*, COUNT(t.id) as form_count FROM oa_form_category c " +
            "LEFT JOIN oa_form_template t ON c.id = t.category_id AND t.deleted = 0 " +
            "WHERE c.deleted = 0 GROUP BY c.id ORDER BY c.sort")
    List<OaFormCategory> selectListWithFormCount();

    /**
     * 获取子分类数量
     */
    @Select("SELECT COUNT(*) FROM oa_form_category WHERE parent_id = #{parentId} AND deleted = 0")
    int countByParentId(@Param("parentId") Long parentId);
}
