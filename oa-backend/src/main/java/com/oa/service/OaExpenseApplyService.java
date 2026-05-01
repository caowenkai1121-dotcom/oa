package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.ExpenseApplyDTO;
import com.oa.entity.OaExpenseApply;
import com.oa.vo.ExpenseApplyVO;

/**
 * 报销申请服务接口
 */
public interface OaExpenseApplyService extends IService<OaExpenseApply> {

    /**
     * 分页查询用户报销申请
     */
    IPage<ExpenseApplyVO> getUserPage(Page<ExpenseApplyVO> page, Long userId);

    /**
     * 提交报销申请
     */
    Long submitApply(ExpenseApplyDTO dto, Long userId);

    /**
     * 更新报销申请
     */
    void updateApply(ExpenseApplyDTO dto, Long userId);

    /**
     * 删除报销申请
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取报销申请详情
     */
    ExpenseApplyVO getDetail(Long id);
}
