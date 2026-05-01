package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.HrEntryApplyDTO;
import com.oa.entity.*;
import com.oa.exception.BusinessException;
import com.oa.mapper.*;
import com.oa.service.OaHrEntryApplyService;
import com.oa.vo.HrEntryApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 入职申请服务实现
 */
@Service
public class OaHrEntryApplyServiceImpl extends ServiceImpl<OaHrEntryApplyMapper, OaHrEntryApply>
        implements OaHrEntryApplyService {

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
    private PasswordEncoder passwordEncoder;

    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();
    private static final Map<Integer, String> GENDER_MAP = new HashMap<>();

    static {
        STATUS_MAP.put(0, "待提交");
        STATUS_MAP.put(1, "审批中");
        STATUS_MAP.put(2, "已通过");
        STATUS_MAP.put(3, "已拒绝");
        STATUS_MAP.put(4, "已撤回");
        STATUS_MAP.put(5, "已退回");

        GENDER_MAP.put(0, "未知");
        GENDER_MAP.put(1, "男");
        GENDER_MAP.put(2, "女");
    }

    @Override
    public IPage<HrEntryApplyVO> getPage(Page<HrEntryApplyVO> page, Long userId, Integer status, String keyword) {
        LambdaQueryWrapper<OaHrEntryApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OaHrEntryApply::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(OaHrEntryApply::getApplicantName, keyword)
                    .or().like(OaHrEntryApply::getPhone, keyword)
                    .or().like(OaHrEntryApply::getIdCard, keyword));
        }
        wrapper.orderByDesc(OaHrEntryApply::getCreateTime);

        Page<OaHrEntryApply> entityPage = new Page<>(page.getCurrent(), page.getSize());
        IPage<OaHrEntryApply> applyPage = page(entityPage, wrapper);
        IPage<HrEntryApplyVO> voPage = applyPage.convert(this::convertToVO);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApply(HrEntryApplyDTO dto, Long userId) {
        // 获取当前用户信息
        SysUser currentUser = userMapper.selectById(userId);
        if (currentUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 获取部门信息
        SysDepartment dept = deptMapper.selectById(dto.getDeptId());
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }

        // 获取流程
        OaApprovalFlow flow;
        if (dto.getFlowId() != null) {
            flow = flowMapper.selectById(dto.getFlowId());
        } else {
            flow = flowMapper.selectByBusinessType("HR_ENTRY");
        }
        if (flow == null) {
            throw new BusinessException("未找到入职审批流程");
        }

        // 创建入职申请
        OaHrEntryApply apply = new OaHrEntryApply();
        apply.setApplicantId(userId);
        apply.setApplicantName(dto.getApplicantName());
        apply.setGender(dto.getGender());
        apply.setBirthDate(dto.getBirthDate());
        apply.setIdCard(dto.getIdCard());
        apply.setPhone(dto.getPhone());
        apply.setEmail(dto.getEmail());
        apply.setDeptId(dto.getDeptId());
        apply.setDeptName(dept.getDeptName());
        apply.setPositionId(dto.getPositionId());
        apply.setPositionName(dto.getPositionName());
        apply.setEntryDate(dto.getEntryDate());
        apply.setProbationMonths(dto.getProbationMonths() != null ? dto.getProbationMonths() : 3);
        apply.setSalary(dto.getSalary());
        apply.setEducation(dto.getEducation());
        apply.setSchool(dto.getSchool());
        apply.setMajor(dto.getMajor());
        apply.setWorkYears(dto.getWorkYears() != null ? dto.getWorkYears() : 0);
        apply.setEmergencyContact(dto.getEmergencyContact());
        apply.setEmergencyPhone(dto.getEmergencyPhone());
        apply.setAddress(dto.getAddress());
        apply.setBankName(dto.getBankName());
        apply.setBankAccount(dto.getBankAccount());
        apply.setResumeAttachment(dto.getResumeAttachment());
        apply.setOtherAttachment(dto.getOtherAttachment());
        apply.setRemark(dto.getRemark());
        apply.setFlowId(flow.getId());
        apply.setStatus(dto.getSubmitNow() != null && dto.getSubmitNow() ? 1 : 0);
        save(apply);

        // 创建审批记录
        OaApprovalRecord record = new OaApprovalRecord();
        record.setBusinessType("HR_ENTRY");
        record.setBusinessId(apply.getId());
        record.setFlowId(flow.getId());
        record.setFlowName(flow.getFlowName());
        record.setApplicantId(userId);
        record.setApplicantName(currentUser.getRealName());
        record.setDeptId(dto.getDeptId());
        record.setDeptName(dept.getDeptName());
        record.setTitle("入职申请 - " + dto.getApplicantName());
        record.setContent("入职部门：" + dept.getDeptName() + "，入职岗位：" + dto.getPositionName());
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
            log.setOperatorName(currentUser.getRealName());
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

        handleNextNode(record, firstNode, nodes, 0);
    }

    /**
     * 处理下一个节点
     */
    private void handleNextNode(OaApprovalRecord record, OaApprovalNode node, java.util.List<OaApprovalNode> nodes, int nodeIndex) {
        Integer nodeType = node.getNodeType();

        if (nodeType == null || nodeType == 1) {
            createNodeTasks(record, node);
        } else if (nodeType == 2) {
            createNodeTasks(record, node);
            if (nodeIndex < nodes.size() - 1) {
                OaApprovalNode nextNode = nodes.get(nodeIndex + 1);
                record.setCurrentNode(nodeIndex + 2);
                recordMapper.updateById(record);
                handleNextNode(record, nextNode, nodes, nodeIndex + 1);
            } else {
                record.setStatus(2);
                recordMapper.updateById(record);
            }
        }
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
            task.setTaskType(node.getNodeType() == 2 ? 2 : 1);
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
    public void updateApply(HrEntryApplyDTO dto, Long userId) {
        OaHrEntryApply apply = getById(dto.getId());
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }
        if (!apply.getApplicantId().equals(userId)) {
            throw new BusinessException("无权修改此申请");
        }
        if (apply.getStatus() != 0 && apply.getStatus() != 5) {
            throw new BusinessException("只能修改草稿或已退回的申请");
        }

        // 获取部门信息
        SysDepartment dept = deptMapper.selectById(dto.getDeptId());

        apply.setApplicantName(dto.getApplicantName());
        apply.setGender(dto.getGender());
        apply.setBirthDate(dto.getBirthDate());
        apply.setIdCard(dto.getIdCard());
        apply.setPhone(dto.getPhone());
        apply.setEmail(dto.getEmail());
        apply.setDeptId(dto.getDeptId());
        apply.setDeptName(dept != null ? dept.getDeptName() : null);
        apply.setPositionId(dto.getPositionId());
        apply.setPositionName(dto.getPositionName());
        apply.setEntryDate(dto.getEntryDate());
        apply.setProbationMonths(dto.getProbationMonths());
        apply.setSalary(dto.getSalary());
        apply.setEducation(dto.getEducation());
        apply.setSchool(dto.getSchool());
        apply.setMajor(dto.getMajor());
        apply.setWorkYears(dto.getWorkYears());
        apply.setEmergencyContact(dto.getEmergencyContact());
        apply.setEmergencyPhone(dto.getEmergencyPhone());
        apply.setAddress(dto.getAddress());
        apply.setBankName(dto.getBankName());
        apply.setBankAccount(dto.getBankAccount());
        apply.setResumeAttachment(dto.getResumeAttachment());
        apply.setOtherAttachment(dto.getOtherAttachment());
        apply.setRemark(dto.getRemark());
        updateById(apply);

        // 更新审批记录
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_ENTRY", apply.getId());
        if (record != null) {
            record.setContent("入职部门：" + apply.getDeptName() + "，入职岗位：" + apply.getPositionName());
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
        OaHrEntryApply apply = getById(id);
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

        OaApprovalRecord record = recordMapper.selectByBusiness("HR_ENTRY", id);
        if (record != null) {
            recordMapper.deleteById(record.getId());
        }
    }

    @Override
    public HrEntryApplyVO getDetail(Long id) {
        OaHrEntryApply apply = getById(id);
        if (apply == null) {
            throw new BusinessException("申请不存在");
        }

        HrEntryApplyVO vo = convertToVO(apply);

        // 获取审批记录ID
        OaApprovalRecord record = recordMapper.selectByBusiness("HR_ENTRY", id);
        if (record != null) {
            vo.setRecordId(record.getId());
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUserAccount(Long entryApplyId) {
        OaHrEntryApply apply = getById(entryApplyId);
        if (apply == null) {
            throw new BusinessException("入职申请不存在");
        }
        if (apply.getStatus() != 2) {
            throw new BusinessException("入职申请未通过审批");
        }
        if (apply.getCreatedUserId() != null) {
            throw new BusinessException("已创建用户账号");
        }

        // 检查手机号是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getPhone, apply.getPhone());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("手机号已被使用");
        }

        // 创建用户账号
        SysUser user = new SysUser();
        user.setUsername(apply.getPhone()); // 使用手机号作为用户名
        user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        user.setRealName(apply.getApplicantName());
        user.setPhone(apply.getPhone());
        user.setEmail(apply.getEmail());
        user.setGender(apply.getGender());
        user.setDeptId(apply.getDeptId());
        user.setPositionId(apply.getPositionId());
        user.setPositionName(apply.getPositionName());
        user.setEntryDate(apply.getEntryDate());
        user.setUserType(1); // 普通员工
        user.setStatus(1); // 启用
        user.setRemark("入职申请自动创建");
        userMapper.insert(user);

        // 更新入职申请记录
        apply.setCreatedUserId(user.getId());
        updateById(apply);

        return user.getId();
    }

    /**
     * 转换为VO
     */
    private HrEntryApplyVO convertToVO(OaHrEntryApply apply) {
        HrEntryApplyVO vo = new HrEntryApplyVO();
        vo.setId(apply.getId());
        vo.setApplicantId(apply.getApplicantId());
        vo.setApplicantName(apply.getApplicantName());
        vo.setGender(apply.getGender());
        vo.setGenderText(GENDER_MAP.getOrDefault(apply.getGender(), "未知"));
        vo.setBirthDate(apply.getBirthDate());
        vo.setIdCard(apply.getIdCard());
        vo.setPhone(apply.getPhone());
        vo.setEmail(apply.getEmail());
        vo.setDeptId(apply.getDeptId());
        vo.setDeptName(apply.getDeptName());
        vo.setPositionId(apply.getPositionId());
        vo.setPositionName(apply.getPositionName());
        vo.setEntryDate(apply.getEntryDate());
        vo.setProbationMonths(apply.getProbationMonths());
        vo.setSalary(apply.getSalary());
        vo.setEducation(apply.getEducation());
        vo.setSchool(apply.getSchool());
        vo.setMajor(apply.getMajor());
        vo.setWorkYears(apply.getWorkYears());
        vo.setEmergencyContact(apply.getEmergencyContact());
        vo.setEmergencyPhone(apply.getEmergencyPhone());
        vo.setAddress(apply.getAddress());
        vo.setBankName(apply.getBankName());
        vo.setBankAccount(apply.getBankAccount());
        vo.setResumeAttachment(apply.getResumeAttachment());
        vo.setOtherAttachment(apply.getOtherAttachment());
        vo.setRemark(apply.getRemark());
        vo.setFlowId(apply.getFlowId());
        vo.setStatus(apply.getStatus());
        vo.setStatusText(STATUS_MAP.getOrDefault(apply.getStatus(), "未知"));
        vo.setCreatedUserId(apply.getCreatedUserId());
        vo.setCreateTime(apply.getCreateTime());
        vo.setUpdateTime(apply.getUpdateTime());
        return vo;
    }
}
