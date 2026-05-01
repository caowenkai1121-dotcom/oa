package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.form.OaFormTemplate;
import com.oa.vo.form.FormTemplateVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表单模板Mapper
 */
@Mapper
public interface OaFormTemplateMapper extends BaseMapper<OaFormTemplate> {

    /**
     * 分页查询模板列表
     */
    @Select("<script>" +
            "SELECT t.*, c.category_name, f.flow_name, u.real_name as create_by_name " +
            "FROM oa_form_template t " +
            "LEFT JOIN oa_form_category c ON t.category_id = c.id " +
            "LEFT JOIN oa_approval_flow f ON t.flow_id = f.id " +
            "LEFT JOIN sys_user u ON t.create_by = u.id " +
            "WHERE t.deleted = 0 " +
            "<if test='categoryId != null'> AND t.category_id = #{categoryId} </if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (t.form_name LIKE CONCAT('%',#{keyword},'%') OR t.form_code LIKE CONCAT('%',#{keyword},'%')) </if>" +
            "<if test='status != null'> AND t.status = #{status} </if>" +
            "<if test='formType != null'> AND t.form_type = #{formType} </if>" +
            "ORDER BY t.sort, t.create_time DESC" +
            "</script>")
    Page<FormTemplateVO> selectPageList(Page<FormTemplateVO> page,
                                         @Param("categoryId") Long categoryId,
                                         @Param("keyword") String keyword,
                                         @Param("status") Integer status,
                                         @Param("formType") Integer formType);

    /**
     * 获取模板详情
     */
    @Select("SELECT t.*, c.category_name, f.flow_name, u.real_name as create_by_name " +
            "FROM oa_form_template t " +
            "LEFT JOIN oa_form_category c ON t.category_id = c.id " +
            "LEFT JOIN oa_approval_flow f ON t.flow_id = f.id " +
            "LEFT JOIN sys_user u ON t.create_by = u.id " +
            "WHERE t.id = #{id} AND t.deleted = 0")
    FormTemplateVO selectDetailById(@Param("id") Long id);

    /**
     * 根据分类获取模板列表
     */
    @Select("SELECT * FROM oa_form_template WHERE category_id = #{categoryId} AND status = 1 AND deleted = 0 ORDER BY sort")
    List<OaFormTemplate> selectByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 检查编码是否存在
     */
    @Select("SELECT COUNT(*) FROM oa_form_template WHERE form_code = #{formCode} AND deleted = 0 AND id != #{excludeId}")
    int countByFormCode(@Param("formCode") String formCode, @Param("excludeId") Long excludeId);

    /**
     * 获取用户可发起的表单列表
     * 管理员(isAdmin参数为true时)可以查看所有已发布的表单
     */
    @Select("<script>" +
            "SELECT t.* FROM oa_form_template t " +
            "WHERE t.status = 1 AND t.deleted = 0 " +
            "<if test='isAdmin != true'>" +
            "AND EXISTS (" +
            "  SELECT 1 FROM oa_form_permission p " +
            "  WHERE p.template_id = t.id AND p.permission_type = 1 " +
            "  AND (p.target_type = 1 " +
            "  <if test='deptId != null'> OR (p.target_type = 2 AND p.target_id = #{deptId}) </if>" +
            "  <if test='roleId != null'> OR (p.target_type = 3 AND p.target_id = #{roleId}) </if>" +
            "  <if test='userId != null'> OR (p.target_type = 4 AND p.target_id = #{userId}) </if>" +
            "  )" +
            ") " +
            "</if>" +
            "ORDER BY t.sort" +
            "</script>")
    List<OaFormTemplate> selectCanSubmit(@Param("userId") Long userId,
                                          @Param("deptId") Long deptId,
                                          @Param("roleId") Long roleId,
                                          @Param("isAdmin") Boolean isAdmin);
}
