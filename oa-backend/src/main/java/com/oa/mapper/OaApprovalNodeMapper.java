package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaApprovalNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 审批节点Mapper
 */
@Mapper
public interface OaApprovalNodeMapper extends BaseMapper<OaApprovalNode> {

    /**
     * 根据流程ID查询节点列表
     */
    @Select("SELECT * FROM oa_approval_node WHERE flow_id = #{flowId} ORDER BY sort ASC")
    List<OaApprovalNode> selectByFlowId(@Param("flowId") Long flowId);
}
