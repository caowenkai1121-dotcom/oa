package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.DocumentDTO;
import com.oa.entity.OaDocument;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaDocumentMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaDocumentService;
import com.oa.vo.DocumentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 公文服务实现
 */
@Service
public class OaDocumentServiceImpl implements OaDocumentService {

    @Autowired
    private OaDocumentMapper documentMapper;

    @Autowired
    private SysUserMapper userMapper;

    private static final AtomicInteger docNoCounter = new AtomicInteger(1);

    @Override
    public DocumentVO create(Long userId, DocumentDTO dto) {
        SysUser user = userMapper.selectById(userId);

        OaDocument doc = new OaDocument();
        doc.setTitle(dto.getTitle());
        doc.setDocType(dto.getDocType());
        doc.setUrgentLevel(dto.getUrgentLevel() != null ? dto.getUrgentLevel() : 1);
        doc.setContent(dto.getContent());
        doc.setAttachments(dto.getAttachments());
        doc.setAuthorId(userId);
        doc.setAuthorName(user.getRealName());
        doc.setDeptId(dto.getDeptId() != null ? dto.getDeptId() : user.getDeptId());
        doc.setScopeType(dto.getScopeType() != null ? dto.getScopeType() : 1);
        doc.setScopeIds(dto.getScopeIds());
        doc.setExpireTime(dto.getExpireTime());
        doc.setStatus(0);
        documentMapper.insert(doc);

        return convertToVO(doc);
    }

    @Override
    public DocumentVO update(Long userId, DocumentDTO dto) {
        OaDocument doc = documentMapper.selectById(dto.getId());
        if (doc == null) {
            throw new BusinessException("公文不存在");
        }
        if (!doc.getAuthorId().equals(userId)) {
            throw new BusinessException("无权修改此公文");
        }
        if (doc.getStatus() >= 3) {
            throw new BusinessException("已发布的公文不能修改");
        }

        doc.setTitle(dto.getTitle());
        doc.setDocType(dto.getDocType());
        doc.setUrgentLevel(dto.getUrgentLevel());
        doc.setContent(dto.getContent());
        doc.setAttachments(dto.getAttachments());
        doc.setDeptId(dto.getDeptId());
        doc.setScopeType(dto.getScopeType());
        doc.setScopeIds(dto.getScopeIds());
        doc.setExpireTime(dto.getExpireTime());
        documentMapper.updateById(doc);

        return convertToVO(doc);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaDocument doc = documentMapper.selectById(id);
        if (doc == null) {
            throw new BusinessException("公文不存在");
        }
        if (!doc.getAuthorId().equals(userId)) {
            throw new BusinessException("无权删除此公文");
        }
        if (doc.getStatus() >= 3) {
            throw new BusinessException("已发布的公文不能删除");
        }
        documentMapper.deleteById(id);
    }

    @Override
    public DocumentVO getById(Long id, Long userId) {
        OaDocument doc = documentMapper.selectById(id);
        return doc != null ? convertToVO(doc) : null;
    }

    @Override
    public DocumentVO submit(Long userId, Long id) {
        OaDocument doc = documentMapper.selectById(id);
        if (doc == null) {
            throw new BusinessException("公文不存在");
        }
        if (!doc.getAuthorId().equals(userId)) {
            throw new BusinessException("无权提交此公文");
        }
        if (doc.getStatus() != 0) {
            throw new BusinessException("只有草稿可以提交审核");
        }
        doc.setStatus(1);
        documentMapper.updateById(doc);
        return convertToVO(doc);
    }

    @Override
    public DocumentVO publish(Long userId, Long id) {
        OaDocument doc = documentMapper.selectById(id);
        if (doc == null) {
            throw new BusinessException("公文不存在");
        }
        // 生成公文编号
        if (doc.getDocNo() == null || doc.getDocNo().isEmpty()) {
            String prefix;
            switch (doc.getDocType()) {
                case 1: prefix = "TZ"; break;
                case 2: prefix = "GG"; break;
                case 3: prefix = "QS"; break;
                case 4: prefix = "BG"; break;
                case 5: prefix = "PF"; break;
                case 6: prefix = "HF"; break;
                default: prefix = "GW"; break;
            }
            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            doc.setDocNo(prefix + dateStr + String.format("%04d", docNoCounter.getAndIncrement()));
        }
        doc.setStatus(3);
        doc.setPublishTime(LocalDateTime.now());
        documentMapper.updateById(doc);
        return convertToVO(doc);
    }

    @Override
    public DocumentVO archive(Long userId, Long id) {
        OaDocument doc = documentMapper.selectById(id);
        if (doc == null) {
            throw new BusinessException("公文不存在");
        }
        doc.setStatus(4);
        documentMapper.updateById(doc);
        return convertToVO(doc);
    }

    @Override
    public Page<DocumentVO> getMyDrafts(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<OaDocument> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaDocument::getAuthorId, userId);
        if (status != null) {
            wrapper.eq(OaDocument::getStatus, status);
        }
        wrapper.orderByDesc(OaDocument::getCreateTime);
        Page<OaDocument> result = documentMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Page<DocumentVO> getPendingApproval(Long userId, Integer pageNum, Integer pageSize) {
        // 简化实现：管理员可以看到所有待审核的
        SysUser user = userMapper.selectById(userId);
        if (user.getUserType() != 3) {
            return new Page<>(pageNum, pageSize, 0);
        }
        Page<OaDocument> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(OaDocument::getStatus, 1, 2);
        wrapper.orderByDesc(OaDocument::getCreateTime);
        Page<OaDocument> result = documentMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Page<DocumentVO> getPublished(Long userId, Integer pageNum, Integer pageSize, Integer docType) {
        Page<OaDocument> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaDocument::getStatus, 3);
        if (docType != null) {
            wrapper.eq(OaDocument::getDocType, docType);
        }
        wrapper.orderByDesc(OaDocument::getPublishTime);
        Page<OaDocument> result = documentMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public void markAsRead(Long userId, Long docId) {
        // 简化实现：实际应记录到oa_document_read表
    }

    private Page<DocumentVO> convertPage(Page<OaDocument> page) {
        Page<DocumentVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private DocumentVO convertToVO(OaDocument doc) {
        DocumentVO vo = new DocumentVO();
        vo.setId(doc.getId());
        vo.setDocNo(doc.getDocNo());
        vo.setTitle(doc.getTitle());
        vo.setDocType(doc.getDocType());
        vo.setDocTypeText(getDocTypeText(doc.getDocType()));
        vo.setUrgentLevel(doc.getUrgentLevel());
        vo.setUrgentLevelText(getUrgentLevelText(doc.getUrgentLevel()));
        vo.setContent(doc.getContent());
        vo.setAttachments(doc.getAttachments());
        vo.setAuthorId(doc.getAuthorId());
        vo.setAuthorName(doc.getAuthorName());
        vo.setDeptId(doc.getDeptId());
        vo.setDeptName(doc.getDeptName());
        vo.setScopeType(doc.getScopeType());
        vo.setScopeTypeText(getScopeTypeText(doc.getScopeType()));
        vo.setScopeIds(doc.getScopeIds());
        vo.setStatus(doc.getStatus());
        vo.setStatusText(getStatusText(doc.getStatus()));
        vo.setPublishTime(doc.getPublishTime());
        vo.setExpireTime(doc.getExpireTime());
        vo.setCreateTime(doc.getCreateTime());
        vo.setUpdateTime(doc.getUpdateTime());
        return vo;
    }

    private String getDocTypeText(Integer docType) {
        if (docType == null) return "通知";
        switch (docType) {
            case 1: return "通知";
            case 2: return "公告";
            case 3: return "请示";
            case 4: return "报告";
            case 5: return "批复";
            case 6: return "函";
            default: return "通知";
        }
    }

    private String getUrgentLevelText(Integer level) {
        if (level == null) return "普通";
        switch (level) {
            case 1: return "普通";
            case 2: return "紧急";
            case 3: return "特急";
            default: return "普通";
        }
    }

    private String getScopeTypeText(Integer scopeType) {
        if (scopeType == null) return "全公司";
        switch (scopeType) {
            case 1: return "全公司";
            case 2: return "指定部门";
            case 3: return "指定人员";
            default: return "全公司";
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) return "草稿";
        switch (status) {
            case 0: return "草稿";
            case 1: return "待审核";
            case 2: return "审核中";
            case 3: return "已发布";
            case 4: return "已归档";
            default: return "草稿";
        }
    }
}
