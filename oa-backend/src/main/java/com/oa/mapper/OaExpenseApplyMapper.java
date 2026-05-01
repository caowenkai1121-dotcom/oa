package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.OaExpenseApply;
import com.oa.vo.ExpenseApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 报销申请Mapper
 */
@Mapper
public interface OaExpenseApplyMapper extends BaseMapper<OaExpenseApply> {

    /**
     * 分页查询用户的报销申请
     */
    @Select("SELECT e.*, u.real_name AS applicant_name, d.dept_name, r.id AS record_id " +
            "FROM oa_expense_apply e " +
            "LEFT JOIN sys_user u ON e.applicant_id = u.id " +
            "LEFT JOIN sys_department d ON u.dept_id = d.id " +
            "LEFT JOIN oa_approval_record r ON r.business_type = 'EXPENSE' AND r.business_id = e.id " +
            "WHERE e.applicant_id = #{userId} " +
            "ORDER BY e.create_time DESC")
    IPage<ExpenseApplyVO> selectUserPage(Page<?> page, @Param("userId") Long userId);
}
