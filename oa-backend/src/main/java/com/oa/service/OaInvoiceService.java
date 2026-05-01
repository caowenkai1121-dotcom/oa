package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.InvoiceDTO;
import com.oa.dto.InvoiceQueryDTO;
import com.oa.vo.InvoiceVO;
import com.oa.vo.OcrResultVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 发票服务接口
 */
public interface OaInvoiceService {

    /**
     * 上传发票并OCR识别
     */
    InvoiceVO upload(Long userId, String userName, MultipartFile file);

    /**
     * OCR识别发票（不上传，仅识别）
     */
    OcrResultVO ocrRecognize(MultipartFile file);

    /**
     * 保存发票（OCR识别后手动修正）
     */
    InvoiceVO save(Long userId, String userName, InvoiceDTO dto);

    /**
     * 更新发票
     */
    InvoiceVO update(Long userId, InvoiceDTO dto);

    /**
     * 删除发票
     */
    void delete(Long userId, Long id);

    /**
     * 获取发票详情
     */
    InvoiceVO getById(Long id);

    /**
     * 分页查询发票列表
     */
    Page<InvoiceVO> getPage(InvoiceQueryDTO queryDTO);

    /**
     * 审核发票
     */
    InvoiceVO audit(Long userId, String userName, Long id, Integer status, String auditRemark);

    /**
     * 导出发票列表
     */
    void export(InvoiceQueryDTO queryDTO, HttpServletResponse response);

    /**
     * 批量删除发票
     */
    void batchDelete(Long userId, List<Long> ids);
}
