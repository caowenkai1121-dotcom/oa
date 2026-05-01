package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.ApprovalActionDTO;
import com.oa.dto.ApprovalSubmitDTO;
import com.oa.vo.ApprovalDetailVO;
import com.oa.vo.ApprovalTaskVO;

/**
 * 审批任务服务接口
 */
public interface OaApprovalTaskService {

    /**
     * 分页查询待办任务
     */
    IPage<ApprovalTaskVO> getTodoList(Page<ApprovalTaskVO> page, Long userId, String keyword);

    /**
     * 分页查询已办任务
     */
    IPage<ApprovalTaskVO> getDoneList(Page<ApprovalTaskVO> page, Long userId, String keyword);

    /**
     * 分页查询我发起的申请
     */
    IPage<ApprovalTaskVO> getMineList(Page<ApprovalTaskVO> page, Long userId, String keyword, Integer status);

    /**
     * 分页查询抄送我的任务
     */
    IPage<ApprovalTaskVO> getCcList(Page<ApprovalTaskVO> page, Long userId);

    /**
     * 获取审批详情
     */
    ApprovalDetailVO getDetail(Long recordId, Long userId);

    /**
     * 执行审批操作
     */
    void executeAction(ApprovalActionDTO dto, Long userId);

    /**
     * 撤回申请
     */
    void withdraw(Long recordId, Long userId);

    /**
     * 获取任务详情
     */
    ApprovalTaskVO getTaskDetail(Long taskId);
}
