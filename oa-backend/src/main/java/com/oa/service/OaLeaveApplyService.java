package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.LeaveApplyDTO;
import com.oa.entity.OaLeaveApply;
import com.oa.vo.LeaveApplyVO;

/**
 * 请假申请服务接口
 */
public interface OaLeaveApplyService extends IService<OaLeaveApply> {

    /**
     * 分页查询用户请假申请
     */
    IPage<LeaveApplyVO> getUserPage(Page<LeaveApplyVO> page, Long userId);

    /**
     * 提交请假申请
     */
    Long submitApply(LeaveApplyDTO dto, Long userId);

    /**
     * 更新请假申请
     */
    void updateApply(LeaveApplyDTO dto, Long userId);

    /**
     * 删除请假申请（仅草稿状态）
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取请假申请详情
     */
    LeaveApplyVO getDetail(Long id);
}
