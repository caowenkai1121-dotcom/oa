package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.FileDTO;
import com.oa.entity.OaFile;
import com.oa.entity.OaFileVersion;
import com.oa.entity.OaFileShare;
import com.oa.mapper.OaFileMapper;
import com.oa.mapper.OaFileVersionMapper;
import com.oa.mapper.OaFileShareMapper;
import com.oa.service.OaFileService;
import com.oa.vo.FileVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 文件服务实现
 */
@Service
public class OaFileServiceImpl implements OaFileService {

    @Autowired
    private OaFileMapper fileMapper;

    @Autowired
    private OaFileVersionMapper fileVersionMapper;

    @Autowired
    private OaFileShareMapper fileShareMapper;

    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    @Override
    @Transactional
    public FileVO upload(Long userId, String userName, MultipartFile file, Long folderId) {
        try {
            // 生成文件存储路径
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;
            String relativePath = datePath + "/" + newFileName;
            String fullPath = uploadPath + relativePath;

            // 创建目录
            Path path = Paths.get(fullPath);
            Files.createDirectories(path.getParent());

            // 保存文件
            file.transferTo(path.toFile());

            // 保存文件记录
            OaFile oaFile = new OaFile();
            oaFile.setFileName(originalFilename);
            oaFile.setFilePath(relativePath);
            oaFile.setFileSize(file.getSize());
            oaFile.setFileType(file.getContentType());
            oaFile.setFileExt(ext.replace(".", ""));
            oaFile.setFolderId(folderId != null ? folderId : 0L);
            oaFile.setOwnerId(userId);
            oaFile.setOwnerName(userName);
            oaFile.setIsPublic(0);
            oaFile.setPermission(3);
            oaFile.setVersion(1);

            fileMapper.insert(oaFile);

            return convertToVO(oaFile);

        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public FileVO update(Long userId, FileDTO dto) {
        OaFile file = fileMapper.selectById(dto.getId());
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        // 检查权限
        Integer permission = checkPermission(userId, dto.getId());
        if (permission < 2) {
            throw new RuntimeException("无权限修改此文件");
        }

        // 如果修改文件名，保存旧版本
        if (dto.getFileName() != null && !dto.getFileName().equals(file.getFileName())) {
            saveVersion(file, userId, file.getOwnerName(), "重命名");
        }

        file.setFileName(dto.getFileName());
        if (dto.getFolderId() != null) {
            file.setFolderId(dto.getFolderId());
        }
        if (dto.getIsPublic() != null) {
            file.setIsPublic(dto.getIsPublic());
        }
        if (dto.getPermission() != null) {
            file.setPermission(dto.getPermission());
        }

        fileMapper.updateById(file);
        return convertToVO(file);
    }

    @Override
    @Transactional
    public FileVO updateContent(Long userId, String userName, Long fileId, String content) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        // 检查权限
        Integer permission = checkPermission(userId, fileId);
        if (permission < 2) {
            throw new RuntimeException("无权限修改此文件");
        }

        // 保存旧版本
        saveVersion(file, userId, userName, "内容更新");

        // 更新文件内容
        try {
            Path path = Paths.get(uploadPath + file.getFilePath());
            Files.write(path, content.getBytes(StandardCharsets.UTF_8));

            // 更新文件大小
            file.setFileSize((long) content.getBytes(StandardCharsets.UTF_8).length);
            file.setVersion(file.getVersion() + 1);
            fileMapper.updateById(file);
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败: " + e.getMessage());
        }

        return convertToVO(file);
    }

    @Override
    @Transactional
    public FileVO updateFileContent(Long userId, String userName, Long fileId, MultipartFile newFile) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        // 检查权限
        Integer permission = checkPermission(userId, fileId);
        if (permission < 2) {
            throw new RuntimeException("无权限修改此文件");
        }

        // 保存旧版本
        saveVersion(file, userId, userName, "文件更新");

        try {
            // 删除旧文件
            Path oldPath = Paths.get(uploadPath + file.getFilePath());
            Files.deleteIfExists(oldPath);

            // 生成新文件存储路径
            String originalFilename = newFile.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String newFileName = UUID.randomUUID().toString().replace("-", "") + ext;
            String relativePath = datePath + "/" + newFileName;
            String fullPath = uploadPath + relativePath;

            // 创建目录
            Path path = Paths.get(fullPath);
            Files.createDirectories(path.getParent());

            // 保存新文件
            newFile.transferTo(path.toFile());

            // 更新文件记录
            file.setFilePath(relativePath);
            file.setFileSize(newFile.getSize());
            file.setFileType(newFile.getContentType());
            file.setFileExt(ext.replace(".", ""));
            if (originalFilename != null && !originalFilename.equals(file.getFileName())) {
                file.setFileName(originalFilename);
            }
            file.setVersion(file.getVersion() + 1);
            fileMapper.updateById(file);

        } catch (IOException e) {
            throw new RuntimeException("文件更新失败: " + e.getMessage());
        }

        return convertToVO(file);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long id) {
        OaFile file = fileMapper.selectById(id);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        // 只有所有者可以删除
        if (!file.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权限删除此文件");
        }

        // 删除物理文件
        try {
            Path path = Paths.get(uploadPath + file.getFilePath());
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // 忽略删除失败
        }

        // 删除版本历史
        LambdaQueryWrapper<OaFileVersion> versionWrapper = new LambdaQueryWrapper<>();
        versionWrapper.eq(OaFileVersion::getFileId, id);
        fileVersionMapper.delete(versionWrapper);

        // 删除分享记录
        LambdaQueryWrapper<OaFileShare> shareWrapper = new LambdaQueryWrapper<>();
        shareWrapper.eq(OaFileShare::getFileId, id);
        fileShareMapper.delete(shareWrapper);

        fileMapper.deleteById(id);
    }

    @Override
    public FileVO getById(Long id) {
        OaFile file = fileMapper.selectById(id);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }
        return convertToVO(file);
    }

    @Override
    public Page<FileVO> getFileList(Long userId, Long folderId, Integer pageNum, Integer pageSize) {
        Page<OaFile> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFile::getFolderId, folderId != null ? folderId : 0L);
        wrapper.and(w -> w.eq(OaFile::getOwnerId, userId).or().eq(OaFile::getIsPublic, 1));
        wrapper.orderByDesc(OaFile::getCreateTime);

        Page<OaFile> result = fileMapper.selectPage(page, wrapper);

        Page<FileVO> voPage = new Page<>(pageNum, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    @Override
    public Page<FileVO> getMyFiles(Long userId, Integer pageNum, Integer pageSize) {
        Page<OaFile> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFile::getOwnerId, userId);
        wrapper.orderByDesc(OaFile::getCreateTime);

        Page<OaFile> result = fileMapper.selectPage(page, wrapper);

        Page<FileVO> voPage = new Page<>(pageNum, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    @Override
    public Page<FileVO> getPublicFiles(Integer pageNum, Integer pageSize) {
        Page<OaFile> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFile::getIsPublic, 1);
        wrapper.orderByDesc(OaFile::getCreateTime);

        Page<OaFile> result = fileMapper.selectPage(page, wrapper);

        Page<FileVO> voPage = new Page<>(pageNum, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    @Override
    public Page<FileVO> getSharedFiles(Long userId, Integer pageNum, Integer pageSize) {
        Page<OaFile> page = new Page<>(pageNum, pageSize);

        // 查询分享给我的文件
        LambdaQueryWrapper<OaFileShare> shareWrapper = new LambdaQueryWrapper<>();
        shareWrapper.eq(OaFileShare::getTargetUserId, userId);
        shareWrapper.eq(OaFileShare::getStatus, 1);
        shareWrapper.and(w -> w.isNull(OaFileShare::getExpireTime)
                .or().gt(OaFileShare::getExpireTime, LocalDateTime.now()));

        List<OaFileShare> shares = fileShareMapper.selectList(shareWrapper);

        if (shares.isEmpty()) {
            return new Page<>(pageNum, pageSize, 0);
        }

        List<Long> fileIds = shares.stream().map(OaFileShare::getFileId).toList();

        LambdaQueryWrapper<OaFile> fileWrapper = new LambdaQueryWrapper<>();
        fileWrapper.in(OaFile::getId, fileIds);
        fileWrapper.orderByDesc(OaFile::getCreateTime);

        Page<OaFile> result = fileMapper.selectPage(page, fileWrapper);

        Page<FileVO> voPage = new Page<>(pageNum, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    @Override
    @Transactional
    public String shareFile(Long userId, Long fileId, Long targetUserId, Integer permission) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }
        if (!file.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权限分享此文件");
        }

        // 检查是否已分享
        LambdaQueryWrapper<OaFileShare> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFileShare::getFileId, fileId);
        wrapper.eq(OaFileShare::getTargetUserId, targetUserId);
        OaFileShare existingShare = fileShareMapper.selectOne(wrapper);

        if (existingShare != null) {
            // 更新权限
            existingShare.setPermission(permission);
            fileShareMapper.updateById(existingShare);
            return "分享权限已更新";
        }

        // 创建分享记录
        OaFileShare share = new OaFileShare();
        share.setFileId(fileId);
        share.setUserId(userId);
        share.setTargetUserId(targetUserId);
        share.setPermission(permission);
        share.setShareCode(UUID.randomUUID().toString().replace("-", "").substring(0, 8));
        share.setStatus(1);
        share.setCreateTime(LocalDateTime.now());
        fileShareMapper.insert(share);

        return "分享成功";
    }

    @Override
    @Transactional
    public Map<String, Object> createShareLink(Long userId, Long fileId, Integer permission, Integer expireDays, String password) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }
        if (!file.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权限分享此文件");
        }

        // 生成分享码
        String shareCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        // 创建分享记录
        OaFileShare share = new OaFileShare();
        share.setFileId(fileId);
        share.setShareCode(shareCode);
        share.setUserId(userId);
        share.setPermission(permission);
        share.setPassword(password);
        share.setStatus(1);

        if (expireDays != null && expireDays > 0) {
            share.setExpireTime(LocalDateTime.now().plusDays(expireDays));
        }

        share.setCreateTime(LocalDateTime.now());
        fileShareMapper.insert(share);

        Map<String, Object> result = new HashMap<>();
        result.put("shareCode", shareCode);
        result.put("shareId", share.getId());
        result.put("permission", permission);
        result.put("expireTime", share.getExpireTime());
        return result;
    }

    @Override
    public FileVO getByShareCode(String shareCode, String password) {
        LambdaQueryWrapper<OaFileShare> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFileShare::getShareCode, shareCode);
        wrapper.eq(OaFileShare::getStatus, 1);
        OaFileShare share = fileShareMapper.selectOne(wrapper);

        if (share == null) {
            throw new RuntimeException("分享链接不存在或已失效");
        }

        // 检查是否过期
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("分享链接已过期");
        }

        // 检查密码
        if (share.getPassword() != null && !share.getPassword().isEmpty()) {
            if (password == null || !share.getPassword().equals(password)) {
                throw new RuntimeException("访问密码错误");
            }
        }

        // 更新访问次数
        share.setViewCount(share.getViewCount() == null ? 1 : share.getViewCount() + 1);
        fileShareMapper.updateById(share);

        return getById(share.getFileId());
    }

    @Override
    public List<Map<String, Object>> getShareRecords(Long userId, Long fileId) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }
        if (!file.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权限查看分享记录");
        }

        LambdaQueryWrapper<OaFileShare> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFileShare::getFileId, fileId);
        wrapper.orderByDesc(OaFileShare::getCreateTime);

        List<OaFileShare> shares = fileShareMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();

        for (OaFileShare share : shares) {
            Map<String, Object> record = new HashMap<>();
            record.put("id", share.getId());
            record.put("fileId", share.getFileId());
            record.put("targetUserId", share.getTargetUserId());
            record.put("shareCode", share.getShareCode());
            record.put("permission", share.getPermission());
            record.put("expireTime", share.getExpireTime());
            record.put("viewCount", share.getViewCount());
            record.put("downloadCount", share.getDownloadCount());
            record.put("status", share.getStatus());
            record.put("createTime", share.getCreateTime());
            result.add(record);
        }

        return result;
    }

    @Override
    @Transactional
    public void cancelShare(Long userId, Long shareId) {
        OaFileShare share = fileShareMapper.selectById(shareId);
        if (share == null) {
            throw new RuntimeException("分享记录不存在");
        }

        OaFile file = fileMapper.selectById(share.getFileId());
        if (file == null || !file.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权限取消分享");
        }

        fileShareMapper.deleteById(shareId);
    }

    @Override
    @Transactional
    public void setPermission(Long userId, Long fileId, Integer isPublic, Integer permission) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }
        if (!file.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权限设置文件权限");
        }

        file.setIsPublic(isPublic);
        file.setPermission(permission);
        fileMapper.updateById(file);
    }

    @Override
    public Integer checkPermission(Long userId, Long fileId) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            return 0;
        }

        // 所有者拥有完全控制权限
        if (file.getOwnerId().equals(userId)) {
            return 3;
        }

        // 检查是否是公开文件
        if (file.getIsPublic() != null && file.getIsPublic() == 1) {
            return file.getPermission() != null ? file.getPermission() : 1;
        }

        // 检查分享记录
        LambdaQueryWrapper<OaFileShare> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFileShare::getFileId, fileId);
        wrapper.eq(OaFileShare::getTargetUserId, userId);
        wrapper.eq(OaFileShare::getStatus, 1);
        wrapper.and(w -> w.isNull(OaFileShare::getExpireTime)
                .or().gt(OaFileShare::getExpireTime, LocalDateTime.now()));

        OaFileShare share = fileShareMapper.selectOne(wrapper);
        if (share != null) {
            return share.getPermission();
        }

        return 0;
    }

    @Override
    public byte[] download(Long id) {
        OaFile file = fileMapper.selectById(id);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        try {
            Path path = Paths.get(uploadPath + file.getFilePath());
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new RuntimeException("文件读取失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getPreview(Long id) {
        OaFile file = fileMapper.selectById(id);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", file.getId());
        result.put("fileName", file.getFileName());
        result.put("fileType", file.getFileType());
        result.put("fileExt", file.getFileExt());
        result.put("fileSize", file.getFileSize());
        result.put("fileSizeText", formatFileSize(file.getFileSize()));

        // 判断是否可预览
        String ext = file.getFileExt();
        boolean canPreview = isPreviewable(ext);
        result.put("canPreview", canPreview);

        // 根据文件类型设置预览方式
        if (canPreview) {
            if (isImage(ext)) {
                result.put("previewType", "image");
                result.put("previewUrl", "/api/file/download/" + id);
            } else if ("pdf".equalsIgnoreCase(ext)) {
                result.put("previewType", "pdf");
                result.put("previewUrl", "/api/file/download/" + id);
            } else if (isTextFile(ext)) {
                result.put("previewType", "text");
                try {
                    Path path = Paths.get(uploadPath + file.getFilePath());
                    String content = Files.readString(path, StandardCharsets.UTF_8);
                    result.put("content", content);
                } catch (IOException e) {
                    result.put("content", "");
                }
            } else {
                result.put("previewType", "other");
            }
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getVersionHistory(Long fileId) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        LambdaQueryWrapper<OaFileVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFileVersion::getFileId, fileId);
        wrapper.orderByDesc(OaFileVersion::getVersion);

        List<OaFileVersion> versions = fileVersionMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();

        for (OaFileVersion version : versions) {
            Map<String, Object> vo = new HashMap<>();
            vo.put("id", version.getId());
            vo.put("version", version.getVersion());
            vo.put("fileSize", version.getFileSize());
            vo.put("fileSizeText", formatFileSize(version.getFileSize()));
            vo.put("userName", version.getUserName());
            vo.put("remark", version.getRemark());
            vo.put("createTime", version.getCreateTime());
            result.add(vo);
        }

        // 添加当前版本
        Map<String, Object> current = new HashMap<>();
        current.put("id", 0L);
        current.put("version", file.getVersion());
        current.put("fileSize", file.getFileSize());
        current.put("fileSizeText", formatFileSize(file.getFileSize()));
        current.put("userName", file.getOwnerName());
        current.put("remark", "当前版本");
        current.put("createTime", file.getUpdateTime());
        result.add(0, current);

        return result;
    }

    @Override
    @Transactional
    public FileVO rollbackVersion(Long userId, String userName, Long fileId, Integer version) {
        OaFile file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new RuntimeException("文件不存在");
        }

        // 检查权限
        Integer permission = checkPermission(userId, fileId);
        if (permission < 2) {
            throw new RuntimeException("无权限操作此文件");
        }

        // 查找目标版本
        LambdaQueryWrapper<OaFileVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFileVersion::getFileId, fileId);
        wrapper.eq(OaFileVersion::getVersion, version);
        OaFileVersion targetVersion = fileVersionMapper.selectOne(wrapper);

        if (targetVersion == null) {
            throw new RuntimeException("版本不存在");
        }

        // 保存当前版本到历史
        saveVersion(file, userId, userName, "回滚前自动保存");

        // 回滚到目标版本
        try {
            // 复制目标版本文件到当前
            Path sourcePath = Paths.get(uploadPath + targetVersion.getFilePath());
            Path targetPath = Paths.get(uploadPath + file.getFilePath());
            Files.copy(sourcePath, targetPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("版本回滚失败: " + e.getMessage());
        }

        file.setFileSize(targetVersion.getFileSize());
        file.setVersion(file.getVersion() + 1);
        fileMapper.updateById(file);

        return convertToVO(file);
    }

    /**
     * 保存文件版本
     */
    private void saveVersion(OaFile file, Long userId, String userName, String remark) {
        try {
            // 复制当前文件作为历史版本
            String ext = file.getFileExt();
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String versionFileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            String versionPath = "versions/" + datePath + "/" + versionFileName;

            Path sourcePath = Paths.get(uploadPath + file.getFilePath());
            Path targetPath = Paths.get(uploadPath + versionPath);
            Files.createDirectories(targetPath.getParent());
            Files.copy(sourcePath, targetPath);

            // 保存版本记录
            OaFileVersion version = new OaFileVersion();
            version.setFileId(file.getId());
            version.setVersion(file.getVersion());
            version.setFilePath(versionPath);
            version.setFileSize(file.getFileSize());
            version.setUserId(userId);
            version.setUserName(userName);
            version.setRemark(remark);
            version.setCreateTime(LocalDateTime.now());
            fileVersionMapper.insert(version);
        } catch (IOException e) {
            // 版本保存失败不影响主流程
        }
    }

    private FileVO convertToVO(OaFile file) {
        FileVO vo = new FileVO();
        BeanUtils.copyProperties(file, vo);
        vo.setFileSizeText(formatFileSize(file.getFileSize()));
        return vo;
    }

    private String formatFileSize(Long size) {
        if (size == null || size == 0) return "0 B";
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double fileSize = size;
        while (fileSize >= 1024 && unitIndex < units.length - 1) {
            fileSize /= 1024;
            unitIndex++;
        }
        return String.format("%.2f %s", fileSize, units[unitIndex]);
    }

    private boolean isPreviewable(String ext) {
        if (ext == null) return false;
        String lowerExt = ext.toLowerCase();
        return isImage(lowerExt) || "pdf".equals(lowerExt) || isTextFile(lowerExt);
    }

    private boolean isImage(String ext) {
        if (ext == null) return false;
        String lowerExt = ext.toLowerCase();
        return lowerExt.equals("jpg") || lowerExt.equals("jpeg") ||
               lowerExt.equals("png") || lowerExt.equals("gif") ||
               lowerExt.equals("bmp") || lowerExt.equals("webp");
    }

    private boolean isTextFile(String ext) {
        if (ext == null) return false;
        String lowerExt = ext.toLowerCase();
        return lowerExt.equals("txt") || lowerExt.equals("md") ||
               lowerExt.equals("json") || lowerExt.equals("xml") ||
               lowerExt.equals("html") || lowerExt.equals("css") ||
               lowerExt.equals("js") || lowerExt.equals("ts") ||
               lowerExt.equals("vue") || lowerExt.equals("java") ||
               lowerExt.equals("py") || lowerExt.equals("sql");
    }
}