package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.HrRegularApplyDTO;
import com.oa.entity.*;
import com.oa.exception.BusinessException;
import com.oa.mapper.*;
import com.oa.service.OaHrRegularApplyService;
import com.oa.vo.HrRegularApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

/**
 * 转正申请服务实现
 */
@Service
public class OaHrRegularApplyServiceImpl extends ServiceImpl<OaHrRegularApplyMapper, OaHrRegularApply>
        implements OaHrRegularApplyService {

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

    static {
        STATUS_MAP.put(0, "待提交");
        STATUS_MAP.put(1, "审批中");
        STATUS_MAP.put(2, "已通过");
        STATUS_MAP.put(3, "已拒绝");
        STATUS_MAP.put(4, "已撤回");
        STATUS_MAP.put(5, "已退回");
    }

    @Override
    public IPage<HrRegularApplyVO> getPage(Page<HrRegularApplyVO> page, Long userId, Integer status, String keyword) {
        LambdaQueryWrapper<OaHrRegularApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OaHrRegularApply::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(OaHrRegularApply::getApplicantName, keyword)
                    .or().like(OaHrRegularApply::getDeptName, keyword));
        }
        wrapper.orderByDesc(OaHrRegularApply::getCreateTime);

        Page<OaHrRegularApply> entityPage = new Page<>(page.getCurrent(), page.getSize());
        IPage<OaHrRegularApply> applyPage = page(entityPage, wrapper);
        IPage<HrRegularApplyVO> voPage = applyPage.convert(this::convertToVO);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApply(HrRegularApplyDTO dto, Long userId) {
        // 获取当前用户信息
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getEntryDate() == null) {
            throw new BusinessException("您不是试用期员工，无法申请转正");
        }

        // 检查是否已有转正申请
        LambdaQueryWrapper<OaHrRegularApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaHrRegularApply::getApplicantId, userId)
                .in(OaHrRegularApply::getStatus, 0, 1);
        if (count(wrapper) > 0) {
            throw new BusinessException("您已有待处理的转正申请");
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
            flow = flowMapper.selectByBusinessType("HR_REGULAR");
        }
        if (flow == null) {
            throw new BusinessException("未找到转正审批流程");
        }

        // 计算试用期
        LocalDate entryDate = user.getEntryDate();
        int probationMonths = 3; // 默认3个月试用期
        LocalDate probationEndDate = entryDate.plusMonths(probationMonths);

        // 创建转正申请
        OaHrRegularApply apply = new OaHrRegularApply();
        apply.setApplicantId(userId);
        apply.setApplicantName(user.getRealName());
        apply.setDeptId(user.getDeptId());
        apply.setDeptName(dept != null ? dept.getDeptName() : null);
        apply.setPositionId(user.getPositionId());
        apply.setPositionName(user.getPositionName());
        apply.setEntryDate(entryDate);
        apply.setProbationStartDate(entryDate);
        apply.setProbationEndDate(probationEndDate);
        apply.setProbationMonths(probationMonths);
        apply.setRegularDate(dto.getRegularDate());
        apply.setWorkSummary(dto.getWorkSummary());
        apply.setAchievements(dto.getAchievements());
        apply.setSelfEvaluation(dto.getSelfEvaluation());
        apply.setImprovements(dto.getImprovements());
        apply.setAttachment(dto.getAttachment());
        apply.setFlowId(flow.getId());
        apply.setStatus(dto.getSubmitNow() != null && dto.getSubmitNow() ? 1 : 0);
        save(apply);

        // 创建审批记录
        OaApprovalRecord record = new OaApprovalRecord();
        record.setBusinessType("HR_REGULAR");
        record.setBusinessId(apply.getId());
        record.setFlowId(flow.getId());
        record.setFlowName(flow.getFlowName());
        record.setApplicantId(userId);
        record.setApplicantName(user.getRealName());
        record.setDeptId(user.getDeptId());
        record.setDeptName(dept != null ? dept.getDeptName() : null);
        record.setTitle("转正申请 - " + user.getRealName());
        record.setContent("试用期：" + entryDate + " 至 " + probationEndDate);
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
    public void updateApply(HrRegularApplyDTO dto, Long userId) {
        OaHrRegularApply apply = getById(dto.getId());
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }
        if (!apply.getApplicantId().equals(userId)) {
            throw new BusinessException("无权修改此申请");
        }
        if (apply.getStatus() != 0 && apply.getStatus() != 5) {
            throw new BusinessException("只能修改草稿或已退回的申请");
        }

        apply.setRegularDate(dto.getRegularDate());
        apply.setWorkSummary(dto.getWorkSummary());
        apply.setAchievements(dto.getAchievements());
        apply.setSelfEvaluation(dto.getSelfEvaluation());
        apply.setImprovements(dto.getImprovements());
        apply.setAttachment(dto.getAttachment());
        updateById(apply);

        // 更新审批记录
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_REGULAR", apply.getId());
        if (record != null) {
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
        OaHrRegularApply apply = getById(id);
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

        OaApprovalRecord record = recordMapper.selectByBusiness("HR_REGULAR", id);
        if (record != null) {
            recordMapper.deleteById(record.getId());
        }
    }

    @Override
    public HrRegularApplyVO getDetail(Long id) {
        OaHrRegularApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        HrRegularApplyVO vo = convertToVO(apply);

        // 获取审批记录ID
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_REGULAR", id);
        if (record != null) {
            vo.setRecordId(record.getId());
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaderEvaluate(Long id, Long leaderId, String evaluation, Integer score, String opinion) {
        OaHrRegularApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        SysUser leader = userMapper.selectById(leaderId);
        if (leader == null) {
            throw new BusinessException("用户不存在");
        }

        apply.setLeaderId(leaderId);
        apply.setLeaderName(leader.getRealName());
        apply.setLeaderEvaluation(evaluation);
        apply.setLeaderScore(score);
        apply.setLeaderOpinion(opinion);
        apply.setLeaderTime(LocalDateTime.now());
        updateById(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void hrConfirm(Long id, Long hrId, String opinion, Boolean approved) {
        OaHrRegularApply apply = getById(id);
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

            // 更新用户为正式员工（可以在这里更新用户状态）
            SysUser applicant = userMapper.selectById(apply.getApplicantId());
            if (applicant != null) {
                // 可以添加转正标记或其他处理
            }
        } else {
            apply.setStatus(3);
        }

        updateById(apply);

        // 更新审批记录状态
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_REGULAR", id);
        if (record != null) {
            record.setStatus(approved ? 2 : 3);
            recordMapper.updateById(record);
        }
    }

    /**
     * 转换为VO
     */
    private HrRegularApplyVO convertToVO(OaHrRegularApply apply) {
        HrRegularApplyVO vo = new HrRegularApplyVO();
        vo.setId(apply.getId());
        vo.setApplicantId(apply.getApplicantId());
        vo.setApplicantName(apply.getApplicantName());
        vo.setDeptId(apply.getDeptId());
        vo.setDeptName(apply.getDeptName());
        vo.setPositionId(apply.getPositionId());
        vo.setPositionName(apply.getPositionName());
        vo.setEntryDate(apply.getEntryDate());
        vo.setProbationStartDate(apply.getProbationStartDate());
        vo.setProbationEndDate(apply.getProbationEndDate());
        vo.setProbationMonths(apply.getProbationMonths());
        vo.setRegularDate(apply.getRegularDate());
        vo.setWorkSummary(apply.getWorkSummary());
        vo.setAchievements(apply.getAchievements());
        vo.setSelfEvaluation(apply.getSelfEvaluation());
        vo.setImprovements(apply.getImprovements());
        vo.setAttachment(apply.getAttachment());
        vo.setFlowId(apply.getFlowId());
        vo.setStatus(apply.getStatus());
        vo.setStatusText(STATUS_MAP.getOrDefault(apply.getStatus(), "未知"));
        vo.setLeaderId(apply.getLeaderId());
        vo.setLeaderName(apply.getLeaderName());
        vo.setLeaderEvaluation(apply.getLeaderEvaluation());
        vo.setLeaderScore(apply.getLeaderScore());
        vo.setLeaderOpinion(apply.getLeaderOpinion());
        vo.setLeaderTime(apply.getLeaderTime());
        vo.setHrId(apply.getHrId());
        vo.setHrName(apply.getHrName());
        vo.setHrOpinion(apply.getHrOpinion());
        vo.setHrTime(apply.getHrTime());
        vo.setCreateTime(apply.getCreateTime());
        vo.setUpdateTime(apply.getUpdateTime());
        return vo;
    }
}
