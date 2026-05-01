package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.form.OaFormAttachment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表单附件Mapper
 */
@Mapper
public interface OaFormAttachmentMapper extends BaseMapper<OaFormAttachment> {

    /**
     * 根据实例ID获取附件列表
     */
    @Select("SELECT a.*, u.real_name as upload_by_name FROM oa_form_attachment a " +
            "LEFT JOIN sys_user u ON a.upload_by = u.id " +
            "WHERE a.instance_id = #{instanceId}")
    List<OaFormAttachment> selectByInstanceId(@Param("instanceId") Long instanceId);

    /**
     * 根据实例ID和字段名获取附件
     */
    @Select("SELECT * FROM oa_form_attachment WHERE instance_id = #{instanceId} AND field_name = #{fieldName}")
    List<OaFormAttachment> selectByInstanceIdAndField(@Param("instanceId") Long instanceId, @Param("fieldName") String fieldName);
}
