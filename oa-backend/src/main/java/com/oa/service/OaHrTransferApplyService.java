package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.HrTransferApplyDTO;
import com.oa.entity.OaHrTransferApply;
import com.oa.vo.HrTransferApplyVO;

/**
 * 调动申请服务接口
 */
public interface OaHrTransferApplyService extends IService<OaHrTransferApply> {

    /**
     * 分页查询调动申请
     */
    IPage<HrTransferApplyVO> getPage(Page<HrTransferApplyVO> page, Long userId, Integer status, String keyword);

    /**
     * 提交调动申请
     */
    Long submitApply(HrTransferApplyDTO dto, Long userId);

    /**
     * 更新调动申请
     */
    void updateApply(HrTransferApplyDTO dto, Long userId);

    /**
     * 删除调动申请（仅草稿状态）
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取调动申请详情
     */
    HrTransferApplyVO getDetail(Long id);

    /**
     * 原部门审批
     */
    void originalDeptApprove(Long id, Long leaderId, String opinion, Boolean approved);

    /**
     * 目标部门审批
     */
    void targetDeptApprove(Long id, Long leaderId, String opinion, Boolean approved);

    /**
     * 人事确认并生效
     */
    void hrConfirm(Long id, Long hrId, String opinion, Boolean approved);
}
