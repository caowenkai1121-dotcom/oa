package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.OaLeaveApply;
import com.oa.vo.LeaveApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 请假申请Mapper
 */
@Mapper
public interface OaLeaveApplyMapper extends BaseMapper<OaLeaveApply> {

    /**
     * 分页查询用户的请假申请
     */
    @Select("SELECT l.*, u.real_name AS applicant_name, d.dept_name, r.id AS record_id " +
            "FROM oa_leave_apply l " +
            "LEFT JOIN sys_user u ON l.applicant_id = u.id " +
            "LEFT JOIN sys_department d ON u.dept_id = d.id " +
            "LEFT JOIN oa_approval_record r ON r.business_type = 'LEAVE' AND r.business_id = l.id " +
            "WHERE l.applicant_id = #{userId} " +
            "ORDER BY l.create_time DESC")
    IPage<LeaveApplyVO> selectUserPage(Page<?> page, @Param("userId") Long userId);
}
