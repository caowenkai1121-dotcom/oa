package com.oa.controller.form;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.form.FormInstanceDTO;
import com.oa.dto.form.FormQueryDTO;
import com.oa.entity.form.OaFormInstance;
import com.oa.service.form.OaFormInstanceService;
import com.oa.vo.form.FormDetailVO;
import com.oa.vo.form.FormInstanceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 表单实例控制器
 */
@RestController
@RequestMapping("/form/instance")
public class OaFormInstanceController {

    @Autowired
    private OaFormInstanceService instanceService;

    /**
     * 分页查询表单实例
     */
    @GetMapping("/page")
    public Result<Page<FormInstanceVO>> pageList(FormQueryDTO query) {
        return Result.success(instanceService.pageList(query));
    }

    /**
     * 获取表单详情
     */
    @GetMapping("/{id}")
    public Result<FormDetailVO> getDetail(@PathVariable Long id) {
        return Result.success(instanceService.getDetail(id));
    }

    /**
     * 保存草稿
     */
    @PostMapping("/draft")
    public Result<Long> saveDraft(@RequestBody @Valid FormInstanceDTO dto) {
        Long id = instanceService.saveDraft(dto);
        return Result.success(id);
    }

    /**
     * 提交表单
     */
    @PostMapping("/submit")
    public Result<Long> submitForm(@RequestBody @Valid FormInstanceDTO dto) {
        Long id = instanceService.submitForm(dto);
        return Result.success(id);
    }

    /**
     * 更新表单实例
     */
    @PutMapping
    public Result<Void> updateInstance(@RequestBody @Valid FormInstanceDTO dto) {
        instanceService.updateInstance(dto);
        return Result.success();
    }

    /**
     * 删除表单实例
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteInstance(@PathVariable Long id) {
        instanceService.deleteInstance(id);
        return Result.success();
    }

    /**
     * 撤回表单
     */
    @PutMapping("/{id}/withdraw")
    public Result<Void> withdrawForm(@PathVariable Long id) {
        instanceService.withdrawForm(id);
        return Result.success();
    }

    /**
     * 我发起的表单
     */
    @GetMapping("/mine")
    public Result<Page<FormInstanceVO>> getMyForms(FormQueryDTO query) {
        return Result.success(instanceService.getMyForms(query));
    }

    /**
     * 待我审批的表单
     */
    @GetMapping("/todo")
    public Result<Page<FormInstanceVO>> getTodoForms(FormQueryDTO query) {
        return Result.success(instanceService.getTodoForms(query));
    }

    /**
     * 抄送我的表单
     */
    @GetMapping("/cc")
    public Result<Page<FormInstanceVO>> getCcForms(FormQueryDTO query) {
        return Result.success(instanceService.getCcForms(query));
    }

    /**
     * 导出表单数据
     */
    @PostMapping("/export")
    public ResponseEntity<byte[]> exportFormData(@RequestBody List<Long> ids, HttpServletResponse response) {
        byte[] data = instanceService.exportFormData(ids);
        String fileName = URLEncoder.encode("表单数据.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    /**
     * 打印表单
     */
    @GetMapping("/{id}/print")
    public Result<String> getPrintContent(@PathVariable Long id) {
        return Result.success(instanceService.getPrintContent(id));
    }

    /**
     * 根据审批记录ID获取表单实例
     */
    @GetMapping("/by-approval/{approvalRecordId}")
    public Result<OaFormInstance> getByApprovalRecordId(@PathVariable Long approvalRecordId) {
        return Result.success(instanceService.getByApprovalRecordId(approvalRecordId));
    }
}
