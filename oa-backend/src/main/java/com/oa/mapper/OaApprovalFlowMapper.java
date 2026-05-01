package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaApprovalFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 审批流程Mapper
 */
@Mapper
public interface OaApprovalFlowMapper extends BaseMapper<OaApprovalFlow> {

    /**
     * 根据业务类型查询启用的流程
     */
    @Select("SELECT f.* FROM oa_approval_flow f " +
            "INNER JOIN oa_approval_type t ON f.type_id = t.id " +
            "WHERE t.type_code = #{businessType} AND f.status = 1 AND f.deleted = 0 " +
            "ORDER BY f.id DESC LIMIT 1")
    OaApprovalFlow selectByBusinessType(@Param("businessType") String businessType);
}
