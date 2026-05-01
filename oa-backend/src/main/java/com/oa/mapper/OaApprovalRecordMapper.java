package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.OaApprovalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 审批记录Mapper
 */
@Mapper
public interface OaApprovalRecordMapper extends BaseMapper<OaApprovalRecord> {

    /**
     * 根据业务类型和业务ID查询记录
     */
    @Select("SELECT * FROM oa_approval_record WHERE business_type = #{businessType} AND business_id = #{businessId}")
    OaApprovalRecord selectByBusiness(@Param("businessType") String businessType, @Param("businessId") Long businessId);
}
