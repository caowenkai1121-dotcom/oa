package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.HrTransferApplyDTO;
import com.oa.entity.*;
import com.oa.exception.BusinessException;
import com.oa.mapper.*;
import com.oa.service.OaHrTransferApplyService;
import com.oa.vo.HrTransferApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 调动申请服务实现
 */
@Service
public class OaHrTransferApplyServiceImpl extends ServiceImpl<OaHrTransferApplyMapper, OaHrTransferApply>
        implements OaHrTransferApplyService {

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

    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();
    private static final Map<Integer, String> TRANSFER_TYPE_MAP = new HashMap<>();

    static {
        STATUS_MAP.put(0, "待提交");
        STATUS_MAP.put(1, "审批中");
        STATUS_MAP.put(2, "已通过");
        STATUS_MAP.put(3, "已拒绝");
        STATUS_MAP.put(4, "已撤回");
        STATUS_MAP.put(5, "已退回");

        TRANSFER_TYPE_MAP.put(1, "部门调动");
        TRANSFER_TYPE_MAP.put(2, "岗位调动");
        TRANSFER_TYPE_MAP.put(3, "部门+岗位调动");
        TRANSFER_TYPE_MAP.put(4, "晋升");
        TRANSFER_TYPE_MAP.put(5, "降职");
    }

    @Override
    public IPage<HrTransferApplyVO> getPage(Page<HrTransferApplyVO> page, Long userId, Integer status, String keyword) {
        LambdaQueryWrapper<OaHrTransferApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OaHrTransferApply::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(OaHrTransferApply::getApplicantName, keyword)
                    .or().like(OaHrTransferApply::getOriginalDeptName, keyword)
                    .or().like(OaHrTransferApply::getTargetDeptName, keyword));
        }
        wrapper.orderByDesc(OaHrTransferApply::getCreateTime);

        Page<OaHrTransferApply> entityPage = new Page<>(page.getCurrent(), page.getSize());
        IPage<OaHrTransferApply> applyPage = page(entityPage, wrapper);
        IPage<HrTransferApplyVO> voPage = applyPage.convert(this::convertToVO);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApply(HrTransferApplyDTO dto, Long userId) {
        // 获取当前用户信息
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 获取目标部门信息
        SysDepartment targetDept = deptMapper.selectById(dto.getTargetDeptId());
        if (targetDept == null) {
            throw new BusinessException("目标部门不存在");
        }

        // 获取原部门信息
        SysDepartment originalDept = null;
        if (user.getDeptId() != null) {
            originalDept = deptMapper.selectById(user.getDeptId());
        }

        // 获取流程
        OaApprovalFlow flow;
        if (dto.getFlowId() != null) {
            flow = flowMapper.selectById(dto.getFlowId());
        } else {
            flow = flowMapper.selectByBusinessType("HR_TRANSFER");
        }
        if (flow == null) {
            throw new BusinessException("未找到调动审批流程");
        }

        // 创建调动申请
        OaHrTransferApply apply = new OaHrTransferApply();
        apply.setApplicantId(userId);
        apply.setApplicantName(user.getRealName());
        apply.setTransferType(dto.getTransferType());
        apply.setOriginalDeptId(user.getDeptId());
        apply.setOriginalDeptName(originalDept != null ? originalDept.getDeptName() : null);
        apply.setOriginalPositionId(user.getPositionId());
        apply.setOriginalPositionName(user.getPositionName());
        apply.setOriginalSalary(dto.getOriginalSalary());
        apply.setTargetDeptId(dto.getTargetDeptId());
        apply.setTargetDeptName(targetDept.getDeptName());
        apply.setTargetPositionId(dto.getTargetPositionId());
        apply.setTargetPositionName(dto.getTargetPositionName());
        apply.setTargetSalary(dto.getTargetSalary());
        apply.setEffectiveDate(dto.getEffectiveDate());
        apply.setTransferReason(dto.getTransferReason());
        apply.setWorkHandover(dto.getWorkHandover());
        apply.setAttachment(dto.getAttachment());
        apply.setFlowId(flow.getId());
        apply.setStatus(dto.getSubmitNow() != null && dto.getSubmitNow() ? 1 : 0);
        save(apply);

        // 创建审批记录
        OaApprovalRecord record = new OaApprovalRecord();
        record.setBusinessType("HR_TRANSFER");
        record.setBusinessId(apply.getId());
        record.setFlowId(flow.getId());
        record.setFlowName(flow.getFlowName());
        record.setApplicantId(userId);
        record.setApplicantName(user.getRealName());
        record.setDeptId(user.getDeptId());
        record.setDeptName(originalDept != null ? originalDept.getDeptName() : null);
        record.setTitle("调动申请 - " + user.getRealName());
        record.setContent("从 " + (originalDept != null ? originalDept.getDeptName() : "无") +
                         " 调动到 " + targetDept.getDeptName());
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
     * 创建第一个审批任务（原部门负责人）
     */
    private void createFirstTask(OaApprovalRecord record, OaApprovalFlow flow) {
        java.util.List<OaApprovalNode> nodes = nodeMapper.selectByFlowId(flow.getId());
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
        java.util.List<Long> approverIds = getApproverIds(record, node);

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
    private java.util.List<Long> getApproverIds(OaApprovalRecord record, OaApprovalNode node) {
        java.util.List<Long> ids = new java.util.ArrayList<>();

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
    public void updateApply(HrTransferApplyDTO dto, Long userId) {
        OaHrTransferApply apply = getById(dto.getId());
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }
        if (!apply.getApplicantId().equals(userId)) {
            throw new BusinessException("无权修改此申请");
        }
        if (apply.getStatus() != 0 && apply.getStatus() != 5) {
            throw new BusinessException("只能修改草稿或已退回的申请");
        }

        SysDepartment targetDept = deptMapper.selectById(dto.getTargetDeptId());

        apply.setTransferType(dto.getTransferType());
        apply.setTargetDeptId(dto.getTargetDeptId());
        apply.setTargetDeptName(targetDept != null ? targetDept.getDeptName() : null);
        apply.setTargetPositionId(dto.getTargetPositionId());
        apply.setTargetPositionName(dto.getTargetPositionName());
        apply.setTargetSalary(dto.getTargetSalary());
        apply.setEffectiveDate(dto.getEffectiveDate());
        apply.setTransferReason(dto.getTransferReason());
        apply.setWorkHandover(dto.getWorkHandover());
        apply.setAttachment(dto.getAttachment());
        updateById(apply);

        // 更新审批记录
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_TRANSFER", apply.getId());
        if (record != null) {
            record.setContent("从 " + apply.getOriginalDeptName() + " 调动到 " + apply.getTargetDeptName());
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
        OaHrTransferApply apply = getById(id);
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

        OaApprovalRecord record = recordMapper.selectByBusiness("HR_TRANSFER", id);
        if (record != null) {
            recordMapper.deleteById(record.getId());
        }
    }

    @Override
    public HrTransferApplyVO getDetail(Long id) {
        OaHrTransferApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        HrTransferApplyVO vo = convertToVO(apply);

        // 获取审批记录ID
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_TRANSFER", id);
        if (record != null) {
            vo.setRecordId(record.getId());
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void originalDeptApprove(Long id, Long leaderId, String opinion, Boolean approved) {
        OaHrTransferApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        SysUser leader = userMapper.selectById(leaderId);
        if (leader == null) {
            throw new BusinessException("用户不存在");
        }

        apply.setOriginalDeptLeaderId(leaderId);
        apply.setOriginalDeptLeaderName(leader.getRealName());
        apply.setOriginalDeptOpinion(opinion);
        apply.setOriginalDeptTime(LocalDateTime.now());

        if (!approved) {
            apply.setStatus(3);
            // 更新审批记录状态
            OaApprovalRecord record = recordMapper.selectByBusiness("HR_TRANSFER", id);
            if (record != null) {
                record.setStatus(3);
                recordMapper.updateById(record);
            }
        }

        updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void targetDeptApprove(Long id, Long leaderId, String opinion, Boolean approved) {
        OaHrTransferApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        SysUser leader = userMapper.selectById(leaderId);
        if (leader == null) {
            throw new BusinessException("用户不存在");
        }

        apply.setTargetDeptLeaderId(leaderId);
        apply.setTargetDeptLeaderName(leader.getRealName());
        apply.setTargetDeptOpinion(opinion);
        apply.setTargetDeptTime(LocalDateTime.now());

        if (!approved) {
            apply.setStatus(3);
            // 更新审批记录状态
            OaApprovalRecord record = recordMapper.selectByBusiness("HR_TRANSFER", id);
            if (record != null) {
                record.setStatus(3);
                recordMapper.updateById(record);
            }
        }

        updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hrConfirm(Long id, Long hrId, String opinion, Boolean approved) {
        OaHrTransferApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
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
            apply.setStatus(2);

            // 更新用户的部门和岗位信息
            SysUser applicant = userMapper.selectById(apply.getApplicantId());
            if (applicant != null) {
                applicant.setDeptId(apply.getTargetDeptId());
                applicant.setPositionId(apply.getTargetPositionId());
                applicant.setPositionName(apply.getTargetPositionName());
                userMapper.updateById(applicant);
            }
        } else {
            apply.setStatus(3);
        }

        updateById(apply);

        // 更新审批记录状态
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_TRANSFER", id);
        if (record != null) {
            record.setStatus(approved ? 2 : 3);
            recordMapper.updateById(record);
        }
    }

    /**
     * 转换为VO
     */
    private HrTransferApplyVO convertToVO(OaHrTransferApply apply) {
        HrTransferApplyVO vo = new HrTransferApplyVO();
        vo.setId(apply.getId());
        vo.setApplicantId(apply.getApplicantId());
        vo.setApplicantName(apply.getApplicantName());
        vo.setTransferType(apply.getTransferType());
        vo.setTransferTypeText(TRANSFER_TYPE_MAP.getOrDefault(apply.getTransferType(), "未知"));
        vo.setOriginalDeptId(apply.getOriginalDeptId());
        vo.setOriginalDeptName(apply.getOriginalDeptName());
        vo.setOriginalPositionId(apply.getOriginalPositionId());
        vo.setOriginalPositionName(apply.getOriginalPositionName());
        vo.setOriginalSalary(apply.getOriginalSalary());
        vo.setTargetDeptId(apply.getTargetDeptId());
        vo.setTargetDeptName(apply.getTargetDeptName());
        vo.setTargetPositionId(apply.getTargetPositionId());
        vo.setTargetPositionName(apply.getTargetPositionName());
        vo.setTargetSalary(apply.getTargetSalary());
        vo.setEffectiveDate(apply.getEffectiveDate());
        vo.setTransferReason(apply.getTransferReason());
        vo.setWorkHandover(apply.getWorkHandover());
        vo.setAttachment(apply.getAttachment());
        vo.setFlowId(apply.getFlowId());
        vo.setStatus(apply.getStatus());
        vo.setStatusText(STATUS_MAP.getOrDefault(apply.getStatus(), "未知"));
        vo.setOriginalDeptLeaderId(apply.getOriginalDeptLeaderId());
        vo.setOriginalDeptLeaderName(apply.getOriginalDeptLeaderName());
        vo.setOriginalDeptOpinion(apply.getOriginalDeptOpinion());
        vo.setOriginalDeptTime(apply.getOriginalDeptTime());
        vo.setTargetDeptLeaderId(apply.getTargetDeptLeaderId());
        vo.setTargetDeptLeaderName(apply.getTargetDeptLeaderName());
        vo.setTargetDeptOpinion(apply.getTargetDeptOpinion());
        vo.setTargetDeptTime(apply.getTargetDeptTime());
        vo.setHrId(apply.getHrId());
        vo.setHrName(apply.getHrName());
        vo.setHrOpinion(apply.getHrOpinion());
        vo.setHrTime(apply.getHrTime());
        vo.setCreateTime(apply.getCreateTime());
        vo.setUpdateTime(apply.getUpdateTime());
        return vo;
    }
}
