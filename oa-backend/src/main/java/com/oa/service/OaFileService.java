package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.FileDTO;
import com.oa.vo.FileVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 文件服务接口
 */
public interface OaFileService {

    /**
     * 上传文件
     */
    FileVO upload(Long userId, String userName, MultipartFile file, Long folderId);

    /**
     * 更新文件信息
     */
    FileVO update(Long userId, FileDTO dto);

    /**
     * 更新文件内容（在线编辑）
     */
    FileVO updateContent(Long userId, String userName, Long fileId, String content);

    /**
     * 通过上传新文件更新文件内容（用于Excel等二进制文件）
     */
    FileVO updateFileContent(Long userId, String userName, Long fileId, MultipartFile file);

    /**
     * 删除文件
     */
    void delete(Long userId, Long id);

    /**
     * 获取文件详情
     */
    FileVO getById(Long id);

    /**
     * 获取文件列表
     */
    Page<FileVO> getFileList(Long userId, Long folderId, Integer pageNum, Integer pageSize);

    /**
     * 获取我的文件
     */
    Page<FileVO> getMyFiles(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取公共文件
     */
    Page<FileVO> getPublicFiles(Integer pageNum, Integer pageSize);

    /**
     * 获取分享给我的文件
     */
    Page<FileVO> getSharedFiles(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 分享文件给用户
     */
    String shareFile(Long userId, Long fileId, Long targetUserId, Integer permission);

    /**
     * 创建分享链接
     */
    Map<String, Object> createShareLink(Long userId, Long fileId, Integer permission, Integer expireDays, String password);

    /**
     * 通过分享码获取文件
     */
    FileVO getByShareCode(String shareCode, String password);

    /**
     * 获取文件的分享记录
     */
    List<Map<String, Object>> getShareRecords(Long userId, Long fileId);

    /**
     * 取消分享
     */
    void cancelShare(Long userId, Long shareId);

    /**
     * 设置文件权限
     */
    void setPermission(Long userId, Long fileId, Integer isPublic, Integer permission);

    /**
     * 检查用户对文件的权限
     */
    Integer checkPermission(Long userId, Long fileId);

    /**
     * 下载文件
     */
    byte[] download(Long id);

    /**
     * 获取文件预览信息
     */
    Map<String, Object> getPreview(Long id);

    /**
     * 获取文件版本历史
     */
    List<Map<String, Object>> getVersionHistory(Long fileId);

    /**
     * 回滚到指定版本
     */
    FileVO rollbackVersion(Long userId, String userName, Long fileId, Integer version);
}
