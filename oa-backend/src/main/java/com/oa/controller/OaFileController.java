package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.FileDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaFileService;
import com.oa.utils.RequestUtils;
import com.oa.vo.FileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 文件管理控制器
 */
@RestController
@RequestMapping("/file")
public class OaFileController {

    @Autowired
    private OaFileService fileService;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<FileVO> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long folderId,
            @RequestParam(required = false) Long updateId) {
        LoginUser user = RequestUtils.getLoginUser();
        // 如果指定了 updateId，则更新现有文件
        if (updateId != null) {
            FileVO vo = fileService.updateFileContent(user.getUserId(), user.getRealName(), updateId, file);
            return Result.success("更新成功", vo);
        }
        FileVO vo = fileService.upload(user.getUserId(), user.getRealName(), file, folderId);
        return Result.success("上传成功", vo);
    }

    /**
     * 更新文件信息
     */
    @PutMapping
    public Result<FileVO> update(@Valid @RequestBody FileDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        FileVO vo = fileService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 更新文件内容（在线编辑）
     */
    @PutMapping("/content/{id}")
    public Result<FileVO> updateContent(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        LoginUser user = RequestUtils.getLoginUser();
        String content = body.get("content");
        FileVO vo = fileService.updateContent(user.getUserId(), user.getRealName(), id, content);
        return Result.success("保存成功", vo);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        fileService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取文件详情
     */
    @GetMapping("/{id}")
    public Result<FileVO> getById(@PathVariable Long id) {
        FileVO vo = fileService.getById(id);
        return Result.success(vo);
    }

    /**
     * 获取文件列表
     */
    @GetMapping("/list")
    public Result<Page<FileVO>> getList(
            @RequestParam(required = false) Long folderId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<FileVO> page = fileService.getFileList(user.getUserId(), folderId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取我的文件
     */
    @GetMapping("/my")
    public Result<Page<FileVO>> getMyFiles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<FileVO> page = fileService.getMyFiles(user.getUserId(), pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取公共文件
     */
    @GetMapping("/public")
    public Result<Page<FileVO>> getPublicFiles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<FileVO> page = fileService.getPublicFiles(pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取分享给我的文件
     */
    @GetMapping("/shared")
    public Result<Page<FileVO>> getSharedFiles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<FileVO> page = fileService.getSharedFiles(user.getUserId(), pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 分享文件给用户
     */
    @PostMapping("/share")
    public Result<String> shareFile(@RequestBody Map<String, Object> params) {
        LoginUser user = RequestUtils.getLoginUser();
        Long fileId = Long.valueOf(params.get("fileId").toString());
        Long targetUserId = Long.valueOf(params.get("targetUserId").toString());
        Integer permission = params.get("permission") != null ?
                Integer.valueOf(params.get("permission").toString()) : 1;

        String result = fileService.shareFile(user.getUserId(), fileId, targetUserId, permission);
        return Result.success(result);
    }

    /**
     * 创建分享链接
     */
    @PostMapping("/share/link")
    public Result<Map<String, Object>> createShareLink(@RequestBody Map<String, Object> params) {
        LoginUser user = RequestUtils.getLoginUser();
        Long fileId = Long.valueOf(params.get("fileId").toString());
        Integer permission = params.get("permission") != null ?
                Integer.valueOf(params.get("permission").toString()) : 1;
        Integer expireDays = params.get("expireDays") != null ?
                Integer.valueOf(params.get("expireDays").toString()) : null;
        String password = (String) params.get("password");

        Map<String, Object> result = fileService.createShareLink(user.getUserId(), fileId, permission, expireDays, password);
        return Result.success("创建成功", result);
    }

    /**
     * 通过分享码获取文件
     */
    @GetMapping("/share/{shareCode}")
    public Result<FileVO> getByShareCode(
            @PathVariable String shareCode,
            @RequestParam(required = false) String password) {
        FileVO vo = fileService.getByShareCode(shareCode, password);
        return Result.success(vo);
    }

    /**
     * 获取文件的分享记录
     */
    @GetMapping("/share/records/{fileId}")
    public Result<List<Map<String, Object>>> getShareRecords(@PathVariable Long fileId) {
        LoginUser user = RequestUtils.getLoginUser();
        List<Map<String, Object>> records = fileService.getShareRecords(user.getUserId(), fileId);
        return Result.success(records);
    }

    /**
     * 取消分享
     */
    @DeleteMapping("/share/{shareId}")
    public Result<?> cancelShare(@PathVariable Long shareId) {
        LoginUser user = RequestUtils.getLoginUser();
        fileService.cancelShare(user.getUserId(), shareId);
        return Result.success("取消成功");
    }

    /**
     * 设置文件权限
     */
    @PutMapping("/permission/{fileId}")
    public Result<?> setPermission(
            @PathVariable Long fileId,
            @RequestBody Map<String, Integer> params) {
        LoginUser user = RequestUtils.getLoginUser();
        Integer isPublic = params.get("isPublic");
        Integer permission = params.get("permission");
        fileService.setPermission(user.getUserId(), fileId, isPublic, permission);
        return Result.success("设置成功");
    }

    /**
     * 检查用户对文件的权限
     */
    @GetMapping("/permission/{fileId}")
    public Result<Integer> checkPermission(@PathVariable Long fileId) {
        LoginUser user = RequestUtils.getLoginUser();
        Integer permission = fileService.checkPermission(user.getUserId(), fileId);
        return Result.success(permission);
    }

    /**
     * 下载文件
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "false") Boolean inline) {
        FileVO file = fileService.getById(id);
        byte[] data = fileService.download(id);

        ByteArrayResource resource = new ByteArrayResource(data);
        String encodedFileName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");

        // 根据参数决定是内联显示还是下载
        String disposition = inline ? "inline" : "attachment";

        // 根据文件类型设置 Content-Type
        MediaType contentType = getMediaType(file.getFileExt());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=\"" + encodedFileName + "\"")
                .contentType(contentType)
                .contentLength(data.length)
                .body(resource);
    }

    /**
     * 根据文件扩展名获取 MediaType
     */
    private MediaType getMediaType(String ext) {
        if (ext == null) return MediaType.APPLICATION_OCTET_STREAM;
        String lowerExt = ext.toLowerCase();
        switch (lowerExt) {
            case "jpg":
            case "jpeg":
                return MediaType.IMAGE_JPEG;
            case "png":
                return MediaType.IMAGE_PNG;
            case "gif":
                return MediaType.IMAGE_GIF;
            case "bmp":
                return MediaType.parseMediaType("image/bmp");
            case "webp":
                return MediaType.parseMediaType("image/webp");
            case "pdf":
                return MediaType.APPLICATION_PDF;
            case "txt":
                return MediaType.TEXT_PLAIN;
            case "html":
                return MediaType.TEXT_HTML;
            case "json":
                return MediaType.APPLICATION_JSON;
            case "xml":
                return MediaType.APPLICATION_XML;
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    /**
     * 获取文件预览信息
     */
    @GetMapping("/preview/{id}")
    public Result<Map<String, Object>> preview(@PathVariable Long id) {
        Map<String, Object> previewInfo = fileService.getPreview(id);
        return Result.success(previewInfo);
    }

    /**
     * 获取文件版本历史
     */
    @GetMapping("/versions/{fileId}")
    public Result<List<Map<String, Object>>> getVersionHistory(@PathVariable Long fileId) {
        List<Map<String, Object>> versions = fileService.getVersionHistory(fileId);
        return Result.success(versions);
    }

    /**
     * 回滚到指定版本
     */
    @PostMapping("/rollback/{fileId}/{version}")
    public Result<FileVO> rollbackVersion(
            @PathVariable Long fileId,
            @PathVariable Integer version) {
        LoginUser user = RequestUtils.getLoginUser();
        FileVO vo = fileService.rollbackVersion(user.getUserId(), user.getRealName(), fileId, version);
        return Result.success("回滚成功", vo);
    }
}