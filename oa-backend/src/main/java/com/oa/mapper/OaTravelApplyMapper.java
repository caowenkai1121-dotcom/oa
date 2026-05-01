package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.OaTravelApply;
import com.oa.vo.TravelApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 出差申请Mapper
 */
@Mapper
public interface OaTravelApplyMapper extends BaseMapper<OaTravelApply> {

    /**
     * 分页查询用户的出差申请
     */
    @Select("SELECT t.*, u.real_name AS applicant_name, d.dept_name, r.id AS record_id " +
            "FROM oa_travel_apply t " +
            "LEFT JOIN sys_user u ON t.applicant_id = u.id " +
            "LEFT JOIN sys_department d ON u.dept_id = d.id " +
            "LEFT JOIN oa_approval_record r ON r.business_type = 'TRAVEL' AND r.business_id = t.id " +
            "WHERE t.applicant_id = #{userId} " +
            "ORDER BY t.create_time DESC")
    IPage<TravelApplyVO> selectUserPage(Page<?> page, @Param("userId") Long userId);
}
