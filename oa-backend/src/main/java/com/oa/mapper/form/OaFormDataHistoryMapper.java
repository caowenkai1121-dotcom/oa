package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.form.OaFormDataHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表单数据历史Mapper
 */
@Mapper
public interface OaFormDataHistoryMapper extends BaseMapper<OaFormDataHistory> {

    /**
     * 获取实例的历史版本列表
     */
    @Select("SELECT * FROM oa_form_data_history WHERE instance_id = #{instanceId} ORDER BY version DESC")
    List<OaFormDataHistory> selectByInstanceId(@Param("instanceId") Long instanceId);

    /**
     * 获取最新版本号
     */
    @Select("SELECT IFNULL(MAX(version), 0) FROM oa_form_data_history WHERE instance_id = #{instanceId}")
    Integer getMaxVersion(@Param("instanceId") Long instanceId);
}
