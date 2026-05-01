package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.form.OaFormVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表单版本Mapper
 */
@Mapper
public interface OaFormVersionMapper extends BaseMapper<OaFormVersion> {

    /**
     * 获取模板的版本列表
     */
    @Select("SELECT * FROM oa_form_version WHERE template_id = #{templateId} ORDER BY version DESC")
    List<OaFormVersion> selectByTemplateId(@Param("templateId") Long templateId);

    /**
     * 获取模板的最新版本
     */
    @Select("SELECT * FROM oa_form_version WHERE template_id = #{templateId} AND status = 1 ORDER BY version DESC LIMIT 1")
    OaFormVersion selectLatestVersion(@Param("templateId") Long templateId);

    /**
     * 获取指定版本
     */
    @Select("SELECT * FROM oa_form_version WHERE template_id = #{templateId} AND version = #{version}")
    OaFormVersion selectByVersion(@Param("templateId") Long templateId, @Param("version") Integer version);
}
