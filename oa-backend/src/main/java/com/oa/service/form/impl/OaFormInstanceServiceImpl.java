package com.oa.service.form.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.dto.form.FormInstanceDTO;
import com.oa.dto.form.FormQueryDTO;
import com.oa.entity.OaApprovalRecord;
import com.oa.entity.form.*;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaApprovalRecordMapper;
import com.oa.mapper.form.*;
import com.oa.security.LoginUser;
import com.oa.service.form.OaFormInstanceService;
import com.oa.service.OaApprovalFlowService;
import com.oa.utils.RequestUtils;
import com.oa.vo.form.FormDetailVO;
import com.oa.vo.form.FormInstanceVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 表单实例服务实现
 */
@Service
public class OaFormInstanceServiceImpl extends ServiceImpl<OaFormInstanceMapper, OaFormInstance> implements OaFormInstanceService {

    @Autowired
    private OaFormTemplateMapper templateMapper;

    @Autowired
    private OaFormAttachmentMapper attachmentMapper;

    @Autowired
    private OaFormDataHistoryMapper dataHistoryMapper;

    @Autowired
    private OaFormLogMapper logMapper;

    @Autowired
    private OaApprovalRecordMapper approvalRecordMapper;

    @Autowired
    private OaApprovalFlowService approvalFlowService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public Page<FormInstanceVO> pageList(FormQueryDTO query) {
        Page<FormInstanceVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        return baseMapper.selectPageList(page,
                query.getTemplateId(),
                query.getCategoryId(),
                query.getFormNo(),
                query.getTitle(),
                query.getApplicantId(),
                query.getDeptId(),
                query.getStatus(),
                query.getIsUrgent(),
                query.getStartTime(),
                query.getEndTime(),
                query.getKeyword());
    }

    @Override
    public FormDetailVO getDetail(Long id) {
        FormInstanceVO instanceVO = baseMapper.selectDetailById(id);
        if (instanceVO == null) {
            throw new BusinessException("表单不存在");
        }

        FormDetailVO detail = new FormDetailVO();
        BeanUtils.copyProperties(instanceVO, detail);

        // 设置状态名称
        detail.setStatusName(getStatusName(instanceVO.getStatus()));

        // 获取附件列表
        List<OaFormAttachment> attachments = attachmentMapper.selectByInstanceId(id);
        detail.setAttachments(attachments.stream().map(a -> {
            FormDetailVO.FormAttachmentVO vo = new FormDetailVO.FormAttachmentVO();
            BeanUtils.copyProperties(a, vo);
            return vo;
        }).collect(Collectors.toList()));

        // 获取操作日志
        List<OaFormLog> logs = logMapper.selectByInstanceId(id);
        detail.setLogs(logs.stream().map(l -> {
            FormDetailVO.FormLogVO vo = new FormDetailVO.FormLogVO();
            BeanUtils.copyProperties(l, vo);
            vo.setOperateTypeName(getOperateTypeName(l.getOperateType()));
            return vo;
        }).collect(Collectors.toList()));

        // 获取审批记录
        if (instanceVO.getApprovalRecordId() != null) {
            // TODO: 获取审批记录
            detail.setApprovalRecords(new ArrayList<>());
        }

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveDraft(FormInstanceDTO dto) {
        LoginUser loginUser = RequestUtils.getLoginUser();

        OaFormTemplate template = templateMapper.selectById(dto.getTemplateId());
        if (template == null) {
            throw new BusinessException("表单模板不存在");
        }

        OaFormInstance instance = new OaFormInstance();
        instance.setTemplateId(dto.getTemplateId());
        instance.setTitle(dto.getTitle() != null ? dto.getTitle() : template.getFormName());
        instance.setApplicantId(loginUser.getUserId());
        instance.setApplicantName(loginUser.getRealName());
        instance.setDeptId(loginUser.getDeptId());
        instance.setDeptName(null); // deptName需要从部门服务获取，暂设为null
        instance.setFormData(dto.getFormData());
        instance.setStatus(0); // 草稿
        instance.setIsUrgent(dto.getIsUrgent() != null ? dto.getIsUrgent() : 0);
        instance.setVersion(1);
        save(instance);

        // 生成表单单号
        String formNo = baseMapper.generateFormNo();
        instance.setFormNo(formNo);
        updateById(instance);

        // 保存数据历史
        saveDataHistory(instance, 1, "创建草稿");

        // 记录操作日志
        saveLog(instance.getId(), instance.getTemplateId(), 1, "创建表单草稿", null, dto.getFormData());

        return instance.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitForm(FormInstanceDTO dto) {
        LoginUser loginUser = RequestUtils.getLoginUser();

        OaFormTemplate template = templateMapper.selectById(dto.getTemplateId());
        if (template == null) {
            throw new BusinessException("表单模板不存在");
        }

        if (template.getStatus() != 1) {
            throw new BusinessException("表单模板未发布，无法提交");
        }

        OaFormInstance instance = new OaFormInstance();
        instance.setTemplateId(dto.getTemplateId());
        instance.setTitle(dto.getTitle() != null ? dto.getTitle() : template.getFormName());
        instance.setApplicantId(loginUser.getUserId());
        instance.setApplicantName(loginUser.getRealName());
        instance.setDeptId(loginUser.getDeptId());
        instance.setDeptName(null); // deptName需要从部门服务获取，暂设为null
        instance.setFormData(dto.getFormData());
        instance.setIsUrgent(dto.getIsUrgent() != null ? dto.getIsUrgent() : 0);
        instance.setVersion(template.getVersion());
        save(instance);

        // 生成表单单号
        String formNo = baseMapper.generateFormNo();
        instance.setFormNo(formNo);

        // 如果绑定了审批流程，发起审批
        if (template.getFlowId() != null && template.getFormType() == 2) {
            // 创建审批记录
            OaApprovalRecord approvalRecord = new OaApprovalRecord();
            approvalRecord.setBusinessType("FORM_" + template.getId());
            approvalRecord.setBusinessId(instance.getId());
            approvalRecord.setApplicantId(loginUser.getUserId());
            approvalRecord.setApplicantName(loginUser.getRealName());
            approvalRecord.setDeptId(loginUser.getDeptId());
            approvalRecord.setDeptName(null); // deptName需要从部门服务获取
            approvalRecord.setTitle(instance.getTitle());
            approvalRecord.setUrgentLevel(instance.getIsUrgent() == 1 ? 2 : 1);
            approvalRecord.setStatus(0); // 待审批
            approvalRecordMapper.insert(approvalRecord);

            instance.setApprovalRecordId(approvalRecord.getId());
            instance.setStatus(1); // 待审批
        } else {
            instance.setStatus(1); // 待审批（普通表单也需要审批或直接通过）
        }

        instance.setSubmitTime(LocalDateTime.now());
        updateById(instance);

        // 保存数据历史
        saveDataHistory(instance, 3, "提交表单");

        // 记录操作日志
        saveLog(instance.getId(), instance.getTemplateId(), 3, "提交表单", null, dto.getFormData());

        return instance.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInstance(FormInstanceDTO dto) {
        OaFormInstance instance = getById(dto.getId());
        if (instance == null) {
            throw new BusinessException("表单不存在");
        }

        if (instance.getStatus() > 0) {
            throw new BusinessException("表单已提交，无法修改");
        }

        String beforeData = instance.getFormData();
        instance.setFormData(dto.getFormData());
        instance.setTitle(dto.getTitle());
        instance.setIsUrgent(dto.getIsUrgent());
        updateById(instance);

        // 保存数据历史
        saveDataHistory(instance, 2, "修改表单");

        // 记录操作日志
        saveLog(instance.getId(), instance.getTemplateId(), 2, "修改表单", beforeData, dto.getFormData());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteInstance(Long id) {
        OaFormInstance instance = getById(id);
        if (instance == null) {
            throw new BusinessException("表单不存在");
        }

        if (instance.getStatus() > 1) {
            throw new BusinessException("表单已提交或审批中，无法删除");
        }

        LoginUser loginUser = RequestUtils.getLoginUser();
        if (!loginUser.getUserId().equals(instance.getApplicantId())) {
            throw new BusinessException("只能删除自己的表单");
        }

        removeById(id);

        // 记录操作日志
        saveLog(id, instance.getTemplateId(), 6, "删除表单", null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawForm(Long id) {
        OaFormInstance instance = getById(id);
        if (instance == null) {
            throw new BusinessException("表单不存在");
        }

        if (instance.getStatus() != 1 && instance.getStatus() != 2) {
            throw new BusinessException("当前状态无法撤回");
        }

        LoginUser loginUser = RequestUtils.getLoginUser();
        if (!loginUser.getUserId().equals(instance.getApplicantId())) {
            throw new BusinessException("只能撤回自己的表单");
        }

        instance.setStatus(5); // 已撤回
        updateById(instance);

        // 保存数据历史
        saveDataHistory(instance, 4, "撤回表单");

        // 记录操作日志
        saveLog(id, instance.getTemplateId(), 4, "撤回表单", null, null);
    }

    @Override
    public Page<FormInstanceVO> getMyForms(FormQueryDTO query) {
        LoginUser loginUser = RequestUtils.getLoginUser();
        query.setApplicantId(loginUser.getUserId());
        return pageList(query);
    }

    @Override
    public Page<FormInstanceVO> getTodoForms(FormQueryDTO query) {
        // TODO: 根据审批流程查询待审批表单
        query.setStatus(1);
        return pageList(query);
    }

    @Override
    public Page<FormInstanceVO> getCcForms(FormQueryDTO query) {
        // TODO: 查询抄送给当前用户的表单
        return new Page<>();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onApprovalPassed(Long instanceId) {
        OaFormInstance instance = getById(instanceId);
        if (instance == null) {
            return;
        }
        instance.setStatus(3); // 已通过
        instance.setCompleteTime(LocalDateTime.now());
        updateById(instance);

        saveLog(instanceId, instance.getTemplateId(), 5, "审批通过", null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onApprovalRejected(Long instanceId, String reason) {
        OaFormInstance instance = getById(instanceId);
        if (instance == null) {
            return;
        }
        instance.setStatus(4); // 已拒绝
        instance.setCompleteTime(LocalDateTime.now());
        updateById(instance);

        saveLog(instanceId, instance.getTemplateId(), 5, "审批拒绝：" + reason, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onApprovalProcessing(Long instanceId) {
        OaFormInstance instance = getById(instanceId);
        if (instance == null) {
            return;
        }
        instance.setStatus(2); // 审批中
        updateById(instance);
    }

    @Override
    public OaFormInstance getByApprovalRecordId(Long approvalRecordId) {
        return baseMapper.selectByApprovalRecordId(approvalRecordId);
    }

    @Override
    public byte[] exportFormData(List<Long> ids) {
        // TODO: 实现导出逻辑
        return new byte[0];
    }

    @Override
    public String getPrintContent(Long id) {
        FormDetailVO detail = getDetail(id);
        // TODO: 根据打印模板生成HTML
        return generateDefaultPrintHtml(detail);
    }

    /**
     * 保存数据历史
     */
    private void saveDataHistory(OaFormInstance instance, int operateType, String remark) {
        LoginUser loginUser = RequestUtils.getLoginUser();

        OaFormDataHistory history = new OaFormDataHistory();
        history.setInstanceId(instance.getId());
        history.setFormData(instance.getFormData());
        history.setVersion(dataHistoryMapper.getMaxVersion(instance.getId()) + 1);
        history.setOperateType(operateType);
        history.setOperatorId(loginUser.getUserId());
        history.setOperatorName(loginUser.getRealName());
        history.setRemark(remark);
        dataHistoryMapper.insert(history);
    }

    /**
     * 保存操作日志
     */
    private void saveLog(Long instanceId, Long templateId, int operateType, String operateDesc, String beforeData, String afterData) {
        LoginUser loginUser = RequestUtils.getLoginUser();

        OaFormLog log = new OaFormLog();
        log.setInstanceId(instanceId);
        log.setTemplateId(templateId);
        log.setOperateType(operateType);
        log.setOperateDesc(operateDesc);
        log.setBeforeData(beforeData);
        log.setAfterData(afterData);
        log.setOperatorId(loginUser.getUserId());
        log.setOperatorName(loginUser.getRealName());
        log.setIp(RequestUtils.getIp());
        logMapper.insert(log);
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "草稿";
            case 1: return "待审批";
            case 2: return "审批中";
            case 3: return "已通过";
            case 4: return "已拒绝";
            case 5: return "已撤回";
            default: return "未知";
        }
    }

    /**
     * 获取操作类型名称
     */
    private String getOperateTypeName(Integer operateType) {
        if (operateType == null) return "未知";
        switch (operateType) {
            case 1: return "创建";
            case 2: return "编辑";
            case 3: return "提交";
            case 4: return "撤回";
            case 5: return "审批";
            case 6: return "删除";
            case 7: return "导出";
            case 8: return "打印";
            default: return "未知";
        }
    }

    /**
     * 生成默认打印HTML
     */
    private String generateDefaultPrintHtml(FormDetailVO detail) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><meta charset='UTF-8'><title>").append(detail.getTitle()).append("</title>");
        html.append("<style>");
        html.append("body { font-family: SimSun; padding: 20mm; }");
        html.append(".header { text-align: center; margin-bottom: 20px; }");
        html.append(".header h1 { font-size: 18pt; margin: 0; }");
        html.append(".info { margin-bottom: 20px; }");
        html.append(".info span { margin-right: 30px; }");
        html.append("</style></head><body>");
        html.append("<div class='header'><h1>").append(detail.getTitle()).append("</h1></div>");
        html.append("<div class='info'>");
        html.append("<span>单号：").append(detail.getFormNo()).append("</span>");
        html.append("<span>申请人：").append(detail.getApplicantName()).append("</span>");
        html.append("<span>申请时间：").append(detail.getCreateTime()).append("</span>");
        html.append("</div>");
        html.append("<div class='content'>");
        // TODO: 解析formData并显示
        html.append("</div>");
        html.append("</body></html>");
        return html.toString();
    }
}
