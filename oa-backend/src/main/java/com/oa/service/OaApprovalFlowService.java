package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.ApprovalFlowDTO;
import com.oa.entity.OaApprovalFlow;
import com.oa.entity.OaApprovalNode;
import com.oa.vo.ApprovalNodeVO;

import java.util.List;

/**
 * 审批流程服务接口
 */
public interface OaApprovalFlowService extends IService<OaApprovalFlow> {

    /**
     * 分页查询流程列表
     */
    Page<OaApprovalFlow> pageList(Page<OaApprovalFlow> page, String keyword, Integer status);

    /**
     * 创建流程
     */
    void createFlow(ApprovalFlowDTO dto);

    /**
     * 更新流程
     */
    void updateFlow(ApprovalFlowDTO dto);

    /**
     * 删除流程
     */
    void deleteFlow(Long id);

    /**
     * 启用/禁用流程
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取流程详情（包含节点）
     */
    OaApprovalFlow getFlowDetail(Long id);

    /**
     * 获取流程节点列表
     */
    List<OaApprovalNode> getFlowNodes(Long flowId);

    /**
     * 根据业务类型获取流程
     */
    OaApprovalFlow getFlowByBusinessType(String businessType);
}
