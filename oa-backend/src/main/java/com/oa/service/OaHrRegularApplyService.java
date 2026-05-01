package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.HrRegularApplyDTO;
import com.oa.entity.OaHrRegularApply;
import com.oa.vo.HrRegularApplyVO;

/**
 * 转正申请服务接口
 */
public interface OaHrRegularApplyService extends IService<OaHrRegularApply> {

    /**
     * 分页查询转正申请
     */
    IPage<HrRegularApplyVO> getPage(Page<HrRegularApplyVO> page, Long userId, Integer status, String keyword);

    /**
     * 提交转正申请
     */
    Long submitApply(HrRegularApplyDTO dto, Long userId);

    /**
     * 更新转正申请
     */
    void updateApply(HrRegularApplyDTO dto, Long userId);

    /**
     * 删除转正申请（仅草稿状态）
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取转正申请详情
     */
    HrRegularApplyVO getDetail(Long id);

    /**
     * 领导评价
     */
    void leaderEvaluate(Long id, Long leaderId, String evaluation, Integer score, String opinion);

    /**
     * 人事确认
     */
    void hrConfirm(Long id, Long hrId, String opinion, Boolean approved);
}
