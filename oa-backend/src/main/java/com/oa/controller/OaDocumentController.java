package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.DocumentDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaDocumentService;
import com.oa.utils.RequestUtils;
import com.oa.vo.DocumentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 公文控制器
 */
@RestController
@RequestMapping("/document")
public class OaDocumentController {

    @Autowired
    private OaDocumentService documentService;

    /**
     * 创建公文
     */
    @PostMapping
    public Result<DocumentVO> create(@Valid @RequestBody DocumentDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        DocumentVO vo = documentService.create(user.getUserId(), dto);
        return Result.success("创建成功", vo);
    }

    /**
     * 更新公文
     */
    @PutMapping
    public Result<DocumentVO> update(@Valid @RequestBody DocumentDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        DocumentVO vo = documentService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除公文
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        documentService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取公文详情
     */
    @GetMapping("/{id}")
    public Result<DocumentVO> getById(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        DocumentVO vo = documentService.getById(id, user.getUserId());
        return Result.success(vo);
    }

    /**
     * 提交审核
     */
    @PostMapping("/submit/{id}")
    public Result<DocumentVO> submit(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        DocumentVO vo = documentService.submit(user.getUserId(), id);
        return Result.success("提交成功", vo);
    }

    /**
     * 发布公文
     */
    @PostMapping("/publish/{id}")
    public Result<DocumentVO> publish(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        DocumentVO vo = documentService.publish(user.getUserId(), id);
        return Result.success("发布成功", vo);
    }

    /**
     * 归档公文
     */
    @PostMapping("/archive/{id}")
    public Result<DocumentVO> archive(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        DocumentVO vo = documentService.archive(user.getUserId(), id);
        return Result.success("归档成功", vo);
    }

    /**
     * 获取我起草的公文
     */
    @GetMapping("/drafts")
    public Result<Page<DocumentVO>> getMyDrafts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<DocumentVO> page = documentService.getMyDrafts(user.getUserId(), pageNum, pageSize, status);
        return Result.success(page);
    }

    /**
     * 获取待审核的公文
     */
    @GetMapping("/pending")
    public Result<Page<DocumentVO>> getPendingApproval(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<DocumentVO> page = documentService.getPendingApproval(user.getUserId(), pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取已发布的公文列表
     */
    @GetMapping("/published")
    public Result<Page<DocumentVO>> getPublished(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer docType) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<DocumentVO> page = documentService.getPublished(user.getUserId(), pageNum, pageSize, docType);
        return Result.success(page);
    }

    /**
     * 标记已读
     */
    @PostMapping("/read/{id}")
    public Result<?> markAsRead(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        documentService.markAsRead(user.getUserId(), id);
        return Result.success();
    }
}
