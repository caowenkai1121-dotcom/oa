package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.HrEntryApplyDTO;
import com.oa.entity.OaHrEntryApply;
import com.oa.vo.HrEntryApplyVO;

/**
 * 入职申请服务接口
 */
public interface OaHrEntryApplyService extends IService<OaHrEntryApply> {

    /**
     * 分页查询入职申请
     */
    IPage<HrEntryApplyVO> getPage(Page<HrEntryApplyVO> page, Long userId, Integer status, String keyword);

    /**
     * 提交入职申请
     */
    Long submitApply(HrEntryApplyDTO dto, Long userId);

    /**
     * 更新入职申请
     */
    void updateApply(HrEntryApplyDTO dto, Long userId);

    /**
     * 删除入职申请（仅草稿状态）
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取入职申请详情
     */
    HrEntryApplyVO getDetail(Long id);

    /**
     * 审批通过后创建用户账号
     */
    Long createUserAccount(Long entryApplyId);
}
