package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.InvoiceDTO;
import com.oa.dto.InvoiceQueryDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaInvoiceService;
import com.oa.utils.RequestUtils;
import com.oa.vo.InvoiceVO;
import com.oa.vo.OcrResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 发票控制器
 */
@RestController
@RequestMapping("/invoice")
public class OaInvoiceController {

    @Autowired
    private OaInvoiceService invoiceService;

    /**
     * 上传发票PDF并OCR识别
     */
    @PostMapping("/upload")
    public Result<InvoiceVO> upload(@RequestParam("file") MultipartFile file) {
        LoginUser user = RequestUtils.getLoginUser();
        InvoiceVO vo = invoiceService.upload(user.getUserId(), user.getRealName(), file);
        return Result.success("上传成功", vo);
    }

    /**
     * OCR识别发票（不上传，仅返回识别结果）
     */
    @PostMapping("/ocr")
    public Result<OcrResultVO> ocrRecognize(@RequestParam("file") MultipartFile file) {
        OcrResultVO result = invoiceService.ocrRecognize(file);
        return Result.success(result);
    }

    /**
     * 保存发票（手动录入或OCR识别后修正）
     */
    @PostMapping("/save")
    public Result<InvoiceVO> save(@Valid @RequestBody InvoiceDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        InvoiceVO vo = invoiceService.save(user.getUserId(), user.getRealName(), dto);
        return Result.success("保存成功", vo);
    }

    /**
     * 更新发票
     */
    @PutMapping
    public Result<InvoiceVO> update(@Valid @RequestBody InvoiceDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        InvoiceVO vo = invoiceService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除发票
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        invoiceService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 批量删除发票
     */
    @DeleteMapping("/batch")
    public Result<?> batchDelete(@RequestBody List<Long> ids) {
        LoginUser user = RequestUtils.getLoginUser();
        invoiceService.batchDelete(user.getUserId(), ids);
        return Result.success("删除成功");
    }

    /**
     * 获取发票详情
     */
    @GetMapping("/{id}")
    public Result<InvoiceVO> getById(@PathVariable Long id) {
        InvoiceVO vo = invoiceService.getById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询发票列表
     */
    @GetMapping("/page")
    public Result<Page<InvoiceVO>> getPage(InvoiceQueryDTO queryDTO) {
        Page<InvoiceVO> page = invoiceService.getPage(queryDTO);
        return Result.success(page);
    }

    /**
     * 审核发票
     */
    @PostMapping("/audit/{id}")
    public Result<InvoiceVO> audit(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String auditRemark) {
        LoginUser user = RequestUtils.getLoginUser();
        InvoiceVO vo = invoiceService.audit(user.getUserId(), user.getRealName(), id, status, auditRemark);
        return Result.success("审核成功", vo);
    }

    /**
     * 导出发票列表
     */
    @GetMapping("/export")
    public void export(InvoiceQueryDTO queryDTO, HttpServletResponse response) {
        invoiceService.export(queryDTO, response);
    }
}
