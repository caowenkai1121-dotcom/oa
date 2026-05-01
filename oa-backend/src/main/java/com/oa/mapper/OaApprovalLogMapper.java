package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaApprovalLog;
import com.oa.vo.ApprovalTimelineVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 审批日志Mapper
 */
@Mapper
public interface OaApprovalLogMapper extends BaseMapper<OaApprovalLog> {

    /**
     * 查询审批记录的日志列表
     */
    @Select("SELECT * FROM oa_approval_log WHERE record_id = #{recordId} ORDER BY create_time ASC")
    List<OaApprovalLog> selectByRecordId(@Param("recordId") Long recordId);
}
