package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.OaOvertimeApply;
import com.oa.vo.OvertimeApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 加班申请Mapper
 */
@Mapper
public interface OaOvertimeApplyMapper extends BaseMapper<OaOvertimeApply> {

    /**
     * 分页查询用户的加班申请
     */
    @Select("SELECT o.*, u.real_name AS applicant_name, d.dept_name, r.id AS record_id " +
            "FROM oa_overtime_apply o " +
            "LEFT JOIN sys_user u ON o.applicant_id = u.id " +
            "LEFT JOIN sys_department d ON u.dept_id = d.id " +
            "LEFT JOIN oa_approval_record r ON r.business_type = 'OVERTIME' AND r.business_id = o.id " +
            "WHERE o.applicant_id = #{userId} " +
            "ORDER BY o.create_time DESC")
    IPage<OvertimeApplyVO> selectUserPage(Page<?> page, @Param("userId") Long userId);
}
