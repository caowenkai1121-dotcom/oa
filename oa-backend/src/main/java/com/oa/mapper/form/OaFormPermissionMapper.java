package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.form.OaFormPermission;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表单权限Mapper
 */
@Mapper
public interface OaFormPermissionMapper extends BaseMapper<OaFormPermission> {

    /**
     * 获取模板的权限配置
     */
    @Select("SELECT * FROM oa_form_permission WHERE template_id = #{templateId}")
    List<OaFormPermission> selectByTemplateId(@Param("templateId") Long templateId);

    /**
     * 获取模板指定类型的权限配置
     */
    @Select("SELECT * FROM oa_form_permission WHERE template_id = #{templateId} AND permission_type = #{permissionType}")
    List<OaFormPermission> selectByTemplateIdAndType(@Param("templateId") Long templateId, @Param("permissionType") Integer permissionType);

    /**
     * 删除模板的权限配置
     */
    @Delete("DELETE FROM oa_form_permission WHERE template_id = #{templateId}")
    int deleteByTemplateId(@Param("templateId") Long templateId);
}
