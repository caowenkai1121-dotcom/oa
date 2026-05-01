package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.DocumentDTO;
import com.oa.vo.DocumentVO;

/**
 * 公文服务接口
 */
public interface OaDocumentService {

    /**
     * 创建公文(草稿)
     */
    DocumentVO create(Long userId, DocumentDTO dto);

    /**
     * 更新公文
     */
    DocumentVO update(Long userId, DocumentDTO dto);

    /**
     * 删除公文
     */
    void delete(Long userId, Long id);

    /**
     * 获取公文详情
     */
    DocumentVO getById(Long id, Long userId);

    /**
     * 提交审核
     */
    DocumentVO submit(Long userId, Long id);

    /**
     * 发布公文
     */
    DocumentVO publish(Long userId, Long id);

    /**
     * 归档公文
     */
    DocumentVO archive(Long userId, Long id);

    /**
     * 获取我起草的公文
     */
    Page<DocumentVO> getMyDrafts(Long userId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取待审核的公文
     */
    Page<DocumentVO> getPendingApproval(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取已发布的公文列表
     */
    Page<DocumentVO> getPublished(Long userId, Integer pageNum, Integer pageSize, Integer docType);

    /**
     * 标记已读
     */
    void markAsRead(Long userId, Long docId);
}
