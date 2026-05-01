package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.HrResignApplyDTO;
import com.oa.entity.*;
import com.oa.exception.BusinessException;
import com.oa.mapper.*;
import com.oa.service.OaHrResignApplyService;
import com.oa.vo.HrResignApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 离职申请服务实现
 */
@Service
public class OaHrResignApplyServiceImpl extends ServiceImpl<OaHrResignApplyMapper, OaHrResignApply>
        implements OaHrResignApplyService {

    @Autowired
    private OaApprovalFlowMapper flowMapper;

    @Autowired
    private OaApprovalNodeMapper nodeMapper;

    @Autowired
    private OaApprovalRecordMapper recordMapper;

    @Autowired
    private OaApprovalTaskMapper taskMapper;

    @Autowired
    private OaApprovalLogMapper logMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysDepartmentMapper deptMapper;

    @Autowired
    private OaHrHandoverItemMapper handoverItemMapper;

    @Autowired
    private OaHrAssetReturnMapper assetReturnMapper;

    @Autowired
    private OaAssetRecordMapper assetRecordMapper;

    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();
    private static final Map<Integer, String> RESIGN_TYPE_MAP = new HashMap<>();
    private static final Map<Integer, String> HANDOVER_STATUS_MAP = new HashMap<>();
    private static final Map<Integer, String> ITEM_TYPE_MAP = new HashMap<>();
    private static final Map<Integer, String> RETURN_STATUS_MAP = new HashMap<>();

    static {
        STATUS_MAP.put(0, "待提交");
        STATUS_MAP.put(1, "审批中");
        STATUS_MAP.put(2, "已通过");
        STATUS_MAP.put(3, "已拒绝");
        STATUS_MAP.put(4, "已撤回");
        STATUS_MAP.put(5, "已退回");
        STATUS_MAP.put(6, "已离职");

        RESIGN_TYPE_MAP.put(1, "主动离职");
        RESIGN_TYPE_MAP.put(2, "被动离职");
        RESIGN_TYPE_MAP.put(3, "合同到期");
        RESIGN_TYPE_MAP.put(4, "试用期不通过");

        HANDOVER_STATUS_MAP.put(0, "未开始");
        HANDOVER_STATUS_MAP.put(1, "进行中");
        HANDOVER_STATUS_MAP.put(2, "已完成");

        ITEM_TYPE_MAP.put(1, "工作事项");
        ITEM_TYPE_MAP.put(2, "文档资料");
        ITEM_TYPE_MAP.put(3, "资产设备");
        ITEM_TYPE_MAP.put(4, "账号权限");
        ITEM_TYPE_MAP.put(5, "钥匙门禁");
        ITEM_TYPE_MAP.put(6, "其他");

        RETURN_STATUS_MAP.put(0, "待归还");
        RETURN_STATUS_MAP.put(1, "已归还");
        RETURN_STATUS_MAP.put(2, "损坏赔偿");
        RETURN_STATUS_MAP.put(3, "丢失");
    }

    @Override
    public IPage<HrResignApplyVO> getPage(Page<HrResignApplyVO> page, Long userId, Integer status, String keyword) {
        LambdaQueryWrapper<OaHrResignApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OaHrResignApply::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(OaHrResignApply::getApplicantName, keyword)
                    .or().like(OaHrResignApply::getDeptName, keyword));
        }
        wrapper.orderByDesc(OaHrResignApply::getCreateTime);

        Page<OaHrResignApply> entityPage = new Page<>(page.getCurrent(), page.getSize());
        IPage<OaHrResignApply> applyPage = page(entityPage, wrapper);
        IPage<HrResignApplyVO> voPage = applyPage.convert(this::convertToVO);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApply(HrResignApplyDTO dto, Long userId) {
        // 获取当前用户信息
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查是否已有离职申请
        LambdaQueryWrapper<OaHrResignApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaHrResignApply::getApplicantId, userId)
                .in(OaHrResignApply::getStatus, 0, 1, 2);
        if (count(wrapper) > 0) {
            throw new BusinessException("您已有待处理的离职申请");
        }

        // 获取部门信息
        SysDepartment dept = null;
        if (user.getDeptId() != null) {
            dept = deptMapper.selectById(user.getDeptId());
        }

        // 获取流程
        OaApprovalFlow flow;
        if (dto.getFlowId() != null) {
            flow = flowMapper.selectById(dto.getFlowId());
        } else {
            flow = flowMapper.selectByBusinessType("HR_RESIGN");
        }
        if (flow == null) {
            throw new BusinessException("未找到离职审批流程");
        }

        // 创建离职申请
        OaHrResignApply apply = new OaHrResignApply();
        apply.setApplicantId(userId);
        apply.setApplicantName(user.getRealName());
        apply.setDeptId(user.getDeptId());
        apply.setDeptName(dept != null ? dept.getDeptName() : null);
        apply.setPositionId(user.getPositionId());
        apply.setPositionName(user.getPositionName());
        apply.setEntryDate(user.getEntryDate());
        apply.setResignType(dto.getResignType());
        apply.setResignReason(dto.getResignReason());
        apply.setExpectedLeaveDate(dto.getExpectedLeaveDate());
        apply.setWorkHandover(dto.getWorkHandover());
        apply.setAttachment(dto.getAttachment());
        apply.setFlowId(flow.getId());
        apply.setStatus(dto.getSubmitNow() != null && dto.getSubmitNow() ? 1 : 0);
        apply.setHandoverStatus(0);
        apply.setFinanceStatus(0);
        apply.setAccountDisabled(0);
        save(apply);

        // 创建交接清单
        if (dto.getHandoverItems() != null && !dto.getHandoverItems().isEmpty()) {
            List<OaHrHandoverItem> items = dto.getHandoverItems().stream().map(itemDTO -> {
                OaHrHandoverItem item = new OaHrHandoverItem();
                item.setResignId(apply.getId());
                item.setItemType(itemDTO.getItemType());
                item.setItemName(itemDTO.getItemName());
                item.setItemContent(itemDTO.getItemContent());
                item.setReceiverId(itemDTO.getReceiverId());
                item.setRemark(itemDTO.getRemark());
                item.setStatus(0);
                if (itemDTO.getReceiverId() != null) {
                    SysUser receiver = userMapper.selectById(itemDTO.getReceiverId());
                    if (receiver != null) {
                        item.setReceiverName(receiver.getRealName());
                    }
                }
                return item;
            }).collect(Collectors.toList());
            for (OaHrHandoverItem item : items) {
                handoverItemMapper.insert(item);
            }
        }

        // 创建审批记录
        OaApprovalRecord record = new OaApprovalRecord();
        record.setBusinessType("HR_RESIGN");
        record.setBusinessId(apply.getId());
        record.setFlowId(flow.getId());
        record.setFlowName(flow.getFlowName());
        record.setApplicantId(userId);
        record.setApplicantName(user.getRealName());
        record.setDeptId(user.getDeptId());
        record.setDeptName(dept != null ? dept.getDeptName() : null);
        record.setTitle("离职申请 - " + user.getRealName());
        record.setContent("离职原因：" + RESIGN_TYPE_MAP.getOrDefault(dto.getResignType(), "未知"));
        record.setUrgentLevel(1);
        record.setStatus(dto.getSubmitNow() != null && dto.getSubmitNow() ? 1 : 0);
        record.setCurrentNode(1);
        if (dto.getSubmitNow() != null && dto.getSubmitNow()) {
            record.setSubmitTime(LocalDateTime.now());
        }
        recordMapper.insert(record);

        // 如果是提交状态，创建审批任务
        if (dto.getSubmitNow() != null && dto.getSubmitNow()) {
            createFirstTask(record, flow);

            OaApprovalLog log = new OaApprovalLog();
            log.setRecordId(record.getId());
            log.setOperatorId(userId);
            log.setOperatorName(user.getRealName());
            log.setAction(7);
            logMapper.insert(log);
        }

        return apply.getId();
    }

    /**
     * 创建第一个审批任务
     */
    private void createFirstTask(OaApprovalRecord record, OaApprovalFlow flow) {
        List<OaApprovalNode> nodes = nodeMapper.selectByFlowId(flow.getId());
        if (nodes.isEmpty()) {
            record.setStatus(2);
            recordMapper.updateById(record);
            return;
        }

        OaApprovalNode firstNode = nodes.get(0);
        record.setCurrentNode(1);
        recordMapper.updateById(record);

        createNodeTasks(record, firstNode);
    }

    /**
     * 创建节点任务
     */
    private void createNodeTasks(OaApprovalRecord record, OaApprovalNode node) {
        List<Long> approverIds = getApproverIds(record, node);

        if (approverIds.isEmpty()) {
            return;
        }

        for (Long approverId : approverIds) {
            SysUser approver = userMapper.selectById(approverId);
            if (approver == null) continue;

            OaApprovalTask task = new OaApprovalTask();
            task.setRecordId(record.getId());
            task.setNodeId(node.getId());
            task.setNodeName(node.getNodeName());
            task.setUserId(approverId);
            task.setUserName(approver.getRealName());
            task.setTaskType(1);
            task.setTaskStatus(0);
            taskMapper.insert(task);
        }
    }

    /**
     * 获取审批人ID列表
     */
    private List<Long> getApproverIds(OaApprovalRecord record, OaApprovalNode node) {
        List<Long> ids = new ArrayList<>();

        if (node.getApproverType() == 1) {
            if (node.getApproverIds() != null && !node.getApproverIds().isEmpty()) {
                ids = com.alibaba.fastjson2.JSON.parseArray(node.getApproverIds(), Long.class);
            }
        } else if (node.getApproverType() == 2) {
            if (record.getDeptId() != null) {
                SysDepartment dept = deptMapper.selectById(record.getDeptId());
                if (dept != null && dept.getLeaderId() != null) {
                    ids.add(dept.getLeaderId());
                }
            }
        }

        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApply(HrResignApplyDTO dto, Long userId) {
        OaHrResignApply apply = getById(dto.getId());
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }
        if (!apply.getApplicantId().equals(userId)) {
            throw new BusinessException("无权修改此申请");
        }
        if (apply.getStatus() != 0 && apply.getStatus() != 5) {
            throw new BusinessException("只能修改草稿或已退回的申请");
        }

        apply.setResignType(dto.getResignType());
        apply.setResignReason(dto.getResignReason());
        apply.setExpectedLeaveDate(dto.getExpectedLeaveDate());
        apply.setWorkHandover(dto.getWorkHandover());
        apply.setAttachment(dto.getAttachment());
        updateById(apply);

        // 更新审批记录
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_RESIGN", apply.getId());
        if (record != null) {
            record.setContent("离职原因：" + RESIGN_TYPE_MAP.getOrDefault(dto.getResignType(), "未知"));
            if (dto.getSubmitNow() != null && dto.getSubmitNow()) {
                record.setStatus(1);
                record.setSubmitTime(LocalDateTime.now());
                recordMapper.updateById(record);

                OaApprovalFlow flow = flowMapper.selectById(apply.getFlowId());
                if (flow != null) {
                    createFirstTask(record, flow);
                }
            } else {
                recordMapper.updateById(record);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteApply(Long id, Long userId) {
        OaHrResignApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }
        if (!apply.getApplicantId().equals(userId)) {
            throw new BusinessException("无权删除此申请");
        }
        if (apply.getStatus() != 0) {
            throw new BusinessException("只能删除草稿状态的申请");
        }

        removeById(id);

        // 删除交接清单
        LambdaQueryWrapper<OaHrHandoverItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaHrHandoverItem::getResignId, id);
        handoverItemMapper.delete(wrapper);

        // 删除审批记录
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_RESIGN", id);
        if (record != null) {
            recordMapper.deleteById(record.getId());
        }
    }

    @Override
    public HrResignApplyVO getDetail(Long id) {
        OaHrResignApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        HrResignApplyVO vo = convertToVO(apply);

        // 获取审批记录ID
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_RESIGN", id);
        if (record != null) {
            vo.setRecordId(record.getId());
        }

        // 获取交接清单
        LambdaQueryWrapper<OaHrHandoverItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OaHrHandoverItem::getResignId, id);
        List<OaHrHandoverItem> items = handoverItemMapper.selectList(itemWrapper);
        List<HrResignApplyVO.HandoverItemVO> itemVOs = items.stream().map(this::convertHandoverItemToVO).collect(Collectors.toList());
        vo.setHandoverItems(itemVOs);

        // 获取资产归还列表
        LambdaQueryWrapper<OaHrAssetReturn> assetWrapper = new LambdaQueryWrapper<>();
        assetWrapper.eq(OaHrAssetReturn::getResignId, id);
        List<OaHrAssetReturn> assets = assetReturnMapper.selectList(assetWrapper);
        List<HrResignApplyVO.AssetReturnVO> assetVOs = assets.stream().map(this::convertAssetReturnToVO).collect(Collectors.toList());
        vo.setAssetReturns(assetVOs);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaderApprove(Long id, Long leaderId, String opinion, Boolean approved) {
        OaHrResignApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        SysUser leader = userMapper.selectById(leaderId);
        if (leader == null) {
            throw new BusinessException("用户不存在");
        }

        apply.setLeaderId(leaderId);
        apply.setLeaderName(leader.getRealName());
        apply.setLeaderOpinion(opinion);
        apply.setLeaderTime(LocalDateTime.now());

        if (!approved) {
            apply.setStatus(3);
            // 更新审批记录状态
            OaApprovalRecord record = recordMapper.selectByBusiness("HR_RESIGN", id);
            if (record != null) {
                record.setStatus(3);
                recordMapper.updateById(record);
            }
        } else {
            // 更新交接状态为进行中
            apply.setHandoverStatus(1);
        }

        updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handoverConfirm(Long id, Long confirmId) {
        OaHrResignApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        SysUser confirm = userMapper.selectById(confirmId);
        if (confirm == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查所有交接项是否完成
        LambdaQueryWrapper<OaHrHandoverItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaHrHandoverItem::getResignId, id)
                .eq(OaHrHandoverItem::getStatus, 0);
        if (handoverItemMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("还有未完成的交接项");
        }

        apply.setHandoverStatus(2);
        apply.setHandoverConfirmId(confirmId);
        apply.setHandoverConfirmName(confirm.getRealName());
        apply.setHandoverConfirmTime(LocalDateTime.now());
        updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void financeConfirm(Long id, Long financeId, String opinion) {
        OaHrResignApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        SysUser finance = userMapper.selectById(financeId);
        if (finance == null) {
            throw new BusinessException("用户不存在");
        }

        apply.setFinanceStatus(1);
        apply.setFinanceId(financeId);
        apply.setFinanceName(finance.getRealName());
        apply.setFinanceOpinion(opinion);
        apply.setFinanceTime(LocalDateTime.now());
        updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hrConfirm(Long id, Long hrId, String opinion, Boolean approved) {
        OaHrResignApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        // 检查交接是否完成
        if (apply.getHandoverStatus() != 2) {
            throw new BusinessException("工作交接尚未完成");
        }

        // 检查财务是否确认
        if (apply.getFinanceStatus() != 1) {
            throw new BusinessException("财务尚未确认");
        }

        SysUser hr = userMapper.selectById(hrId);
        if (hr == null) {
            throw new BusinessException("用户不存在");
        }

        apply.setHrId(hrId);
        apply.setHrName(hr.getRealName());
        apply.setHrOpinion(opinion);
        apply.setHrTime(LocalDateTime.now());

        if (approved) {
            apply.setStatus(6);
            apply.setActualLeaveDate(LocalDate.now());
            apply.setAccountDisabled(1);

            // 禁用用户账号
            SysUser applicant = userMapper.selectById(apply.getApplicantId());
            if (applicant != null) {
                applicant.setStatus(0);
                applicant.setLeaveDate(LocalDateTime.now());
                userMapper.updateById(applicant);
            }
        } else {
            apply.setStatus(3);
        }

        updateById(apply);

        // 更新审批记录状态
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_RESIGN", id);
        if (record != null) {
            record.setStatus(approved ? 2 : 3);
            recordMapper.updateById(record);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addHandoverItem(Long resignId, List<OaHrHandoverItem> items) {
        OaHrResignApply apply = getById(resignId);
        if (apply == null) {
            throw new BusinessException("离职申请不存在");
        }

        for (OaHrHandoverItem item : items) {
            item.setResignId(resignId);
            item.setStatus(0);
            if (item.getReceiverId() != null) {
                SysUser receiver = userMapper.selectById(item.getReceiverId());
                if (receiver != null) {
                    item.setReceiverName(receiver.getRealName());
                }
            }
            handoverItemMapper.insert(item);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateHandoverItemStatus(Long itemId, Integer status, Long receiverId) {
        OaHrHandoverItem item = handoverItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("交接项不存在");
        }

        item.setStatus(status);
        if (status == 1) {
            item.setCompleteTime(LocalDateTime.now());
        }
        if (receiverId != null) {
            item.setReceiverId(receiverId);
            SysUser receiver = userMapper.selectById(receiverId);
            if (receiver != null) {
                item.setReceiverName(receiver.getRealName());
            }
        }
        handoverItemMapper.updateById(item);
    }

    @Override
    public List<HrResignApplyVO.AssetReturnVO> getUserAssets(Long userId) {
        // 查询用户领用的资产
        // 这里假设有资产记录表，实际需要根据项目实际情况调整
        return new ArrayList<>();
    }

    /**
     * 转换为VO
     */
    private HrResignApplyVO convertToVO(OaHrResignApply apply) {
        HrResignApplyVO vo = new HrResignApplyVO();
        vo.setId(apply.getId());
        vo.setApplicantId(apply.getApplicantId());
        vo.setApplicantName(apply.getApplicantName());
        vo.setDeptId(apply.getDeptId());
        vo.setDeptName(apply.getDeptName());
        vo.setPositionId(apply.getPositionId());
        vo.setPositionName(apply.getPositionName());
        vo.setEntryDate(apply.getEntryDate());
        vo.setResignType(apply.getResignType());
        vo.setResignTypeText(RESIGN_TYPE_MAP.getOrDefault(apply.getResignType(), "未知"));
        vo.setResignReason(apply.getResignReason());
        vo.setExpectedLeaveDate(apply.getExpectedLeaveDate());
        vo.setActualLeaveDate(apply.getActualLeaveDate());
        vo.setWorkHandover(apply.getWorkHandover());
        vo.setAttachment(apply.getAttachment());
        vo.setFlowId(apply.getFlowId());
        vo.setStatus(apply.getStatus());
        vo.setStatusText(STATUS_MAP.getOrDefault(apply.getStatus(), "未知"));
        vo.setLeaderId(apply.getLeaderId());
        vo.setLeaderName(apply.getLeaderName());
        vo.setLeaderOpinion(apply.getLeaderOpinion());
        vo.setLeaderTime(apply.getLeaderTime());
        vo.setHandoverStatus(apply.getHandoverStatus());
        vo.setHandoverStatusText(HANDOVER_STATUS_MAP.getOrDefault(apply.getHandoverStatus(), "未知"));
        vo.setHandoverConfirmId(apply.getHandoverConfirmId());
        vo.setHandoverConfirmName(apply.getHandoverConfirmName());
        vo.setHandoverConfirmTime(apply.getHandoverConfirmTime());
        vo.setFinanceStatus(apply.getFinanceStatus());
        vo.setFinanceStatusText(apply.getFinanceStatus() == 0 ? "未确认" : "已确认");
        vo.setFinanceId(apply.getFinanceId());
        vo.setFinanceName(apply.getFinanceName());
        vo.setFinanceOpinion(apply.getFinanceOpinion());
        vo.setFinanceTime(apply.getFinanceTime());
        vo.setHrId(apply.getHrId());
        vo.setHrName(apply.getHrName());
        vo.setHrOpinion(apply.getHrOpinion());
        vo.setHrTime(apply.getHrTime());
        vo.setAccountDisabled(apply.getAccountDisabled());
        vo.setCreateTime(apply.getCreateTime());
        vo.setUpdateTime(apply.getUpdateTime());
        return vo;
    }

    /**
     * 转换交接项为VO
     */
    private HrResignApplyVO.HandoverItemVO convertHandoverItemToVO(OaHrHandoverItem item) {
        HrResignApplyVO.HandoverItemVO vo = new HrResignApplyVO.HandoverItemVO();
        vo.setId(item.getId());
        vo.setItemType(item.getItemType());
        vo.setItemTypeText(ITEM_TYPE_MAP.getOrDefault(item.getItemType(), "未知"));
        vo.setItemName(item.getItemName());
        vo.setItemContent(item.getItemContent());
        vo.setReceiverId(item.getReceiverId());
        vo.setReceiverName(item.getReceiverName());
        vo.setStatus(item.getStatus());
        vo.setStatusText(item.getStatus() == 0 ? "待交接" : "已交接");
        vo.setRemark(item.getRemark());
        vo.setCompleteTime(item.getCompleteTime());
        return vo;
    }

    /**
     * 转换资产归还为VO
     */
    private HrResignApplyVO.AssetReturnVO convertAssetReturnToVO(OaHrAssetReturn asset) {
        HrResignApplyVO.AssetReturnVO vo = new HrResignApplyVO.AssetReturnVO();
        vo.setId(asset.getId());
        vo.setAssetId(asset.getAssetId());
        vo.setAssetName(asset.getAssetName());
        vo.setAssetCode(asset.getAssetCode());
        vo.setReceiveTime(asset.getReceiveTime());
        vo.setReturnStatus(asset.getReturnStatus());
        vo.setReturnStatusText(RETURN_STATUS_MAP.getOrDefault(asset.getReturnStatus(), "未知"));
        vo.setReturnTime(asset.getReturnTime());
        vo.setReceiverId(asset.getReceiverId());
        vo.setReceiverName(asset.getReceiverName());
        vo.setRemark(asset.getRemark());
        return vo;
    }
}
