package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.HrResignApplyDTO;
import com.oa.entity.OaHrHandoverItem;
import com.oa.entity.OaHrResignApply;
import com.oa.vo.HrResignApplyVO;

import java.util.List;

/**
 * 离职申请服务接口
 */
public interface OaHrResignApplyService extends IService<OaHrResignApply> {

    /**
     * 分页查询离职申请
     */
    IPage<HrResignApplyVO> getPage(Page<HrResignApplyVO> page, Long userId, Integer status, String keyword);

    /**
     * 提交离职申请
     */
    Long submitApply(HrResignApplyDTO dto, Long userId);

    /**
     * 更新离职申请
     */
    void updateApply(HrResignApplyDTO dto, Long userId);

    /**
     * 删除离职申请（仅草稿状态）
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取离职申请详情
     */
    HrResignApplyVO getDetail(Long id);

    /**
     * 直属领导审批
     */
    void leaderApprove(Long id, Long leaderId, String opinion, Boolean approved);

    /**
     * 工作交接确认
     */
    void handoverConfirm(Long id, Long confirmId);

    /**
     * 财务确认
     */
    void financeConfirm(Long id, Long financeId, String opinion);

    /**
     * 人事确认并办理离职
     */
    void hrConfirm(Long id, Long hrId, String opinion, Boolean approved);

    /**
     * 添加交接项
     */
    void addHandoverItem(Long resignId, List<OaHrHandoverItem> items);

    /**
     * 更新交接项状态
     */
    void updateHandoverItemStatus(Long itemId, Integer status, Long receiverId);

    /**
     * 获取员工的资产列表
     */
    List<HrResignApplyVO.AssetReturnVO> getUserAssets(Long userId);
}
