package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.form.OaFormLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表单操作日志Mapper
 */
@Mapper
public interface OaFormLogMapper extends BaseMapper<OaFormLog> {

    /**
     * 获取实例的操作日志
     */
    @Select("SELECT * FROM oa_form_log WHERE instance_id = #{instanceId} ORDER BY create_time DESC")
    List<OaFormLog> selectByInstanceId(@Param("instanceId") Long instanceId);

    /**
     * 获取模板的操作日志
     */
    @Select("SELECT * FROM oa_form_log WHERE template_id = #{templateId} ORDER BY create_time DESC LIMIT #{limit}")
    List<OaFormLog> selectByTemplateId(@Param("templateId") Long templateId, @Param("limit") int limit);
}
