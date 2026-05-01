package com.oa.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.InvoiceDTO;
import com.oa.dto.InvoiceQueryDTO;
import com.oa.entity.OaInvoice;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaInvoiceMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaInvoiceService;
import com.oa.service.OcrService;
import com.oa.vo.InvoiceVO;
import com.oa.vo.OcrResultVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 发票服务实现
 */
@Slf4j
@Service
public class OaInvoiceServiceImpl implements OaInvoiceService {

    @Autowired
    private OaInvoiceMapper invoiceMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private OcrService ocrService;

    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    @Override
    public InvoiceVO upload(Long userId, String userName, MultipartFile file) {
        // 保存文件
        String filePath = saveFile(file);

        // OCR识别 - 使用已保存的文件路径进行识别，避免临时文件被清理的问题
        OcrResultVO ocrResult = ocrService.recognizeInvoice(filePath);

        // 创建发票记录
        OaInvoice invoice = new OaInvoice();
        invoice.setFilePath(filePath);
        invoice.setUploadBy(userId);
        invoice.setUploadByName(userName);
        invoice.setStatus(0);
        invoice.setOcrStatus(ocrResult.getSuccess() ? 1 : 2);
        invoice.setOcrTime(LocalDateTime.now());

        if (ocrResult.getSuccess()) {
            // 填充OCR识别结果
            invoice.setInvoiceNo(ocrResult.getInvoiceNo());
            invoice.setInvoiceCode(ocrResult.getInvoiceCode());
            invoice.setInvoiceType(ocrResult.getInvoiceType());
            invoice.setInvoiceTitle(ocrResult.getInvoiceTitle());
            invoice.setAmount(ocrResult.getAmount());
            invoice.setTaxAmount(ocrResult.getTaxAmount());
            invoice.setTotalAmount(ocrResult.getTotalAmount());
            invoice.setInvoiceDate(ocrResult.getInvoiceDate());
            invoice.setSellerName(ocrResult.getSellerName());
            invoice.setSellerTaxNo(ocrResult.getSellerTaxNo());
            invoice.setSellerAddress(ocrResult.getSellerAddress());
            invoice.setSellerBank(ocrResult.getSellerBank());
            invoice.setBuyerName(ocrResult.getBuyerName());
            invoice.setBuyerTaxNo(ocrResult.getBuyerTaxNo());
            invoice.setBuyerAddress(ocrResult.getBuyerAddress());
            invoice.setBuyerBank(ocrResult.getBuyerBank());
            invoice.setCheckCode(ocrResult.getCheckCode());
            invoice.setProvince(ocrResult.getProvince());
            invoice.setCity(ocrResult.getCity());
        } else {
            invoice.setOcrError(ocrResult.getErrorMessage());
        }

        invoiceMapper.insert(invoice);
        return convertToVO(invoice);
    }

    @Override
    public OcrResultVO ocrRecognize(MultipartFile file) {
        // 先保存文件
        String filePath = saveFile(file);

        // 进行OCR识别
        OcrResultVO result = ocrService.recognizeInvoice(filePath);

        // 设置文件路径，供后续保存时使用
        result.setFilePath(filePath);

        return result;
    }

    @Override
    public InvoiceVO save(Long userId, String userName, InvoiceDTO dto) {
        OaInvoice invoice = new OaInvoice();

        // 复制DTO属性
        copyDtoToEntity(dto, invoice);

        invoice.setStatus(0);
        invoice.setUploadBy(userId);
        invoice.setUploadByName(userName);
        invoice.setOcrStatus(0);

        invoiceMapper.insert(invoice);
        return convertToVO(invoice);
    }

    @Override
    public InvoiceVO update(Long userId, InvoiceDTO dto) {
        OaInvoice invoice = invoiceMapper.selectById(dto.getId());
        if (invoice == null) {
            throw new BusinessException("发票不存在");
        }
        if (invoice.getStatus() != 0) {
            throw new BusinessException("已审核的发票不能修改");
        }

        copyDtoToEntity(dto, invoice);
        invoiceMapper.updateById(invoice);
        return convertToVO(invoice);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaInvoice invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw new BusinessException("发票不存在");
        }
        if (invoice.getStatus() != 0) {
            throw new BusinessException("已审核的发票不能删除");
        }

        // 删除文件
        if (StrUtil.isNotBlank(invoice.getFilePath())) {
            FileUtil.del(invoice.getFilePath());
        }

        invoiceMapper.deleteById(id);
    }

    @Override
    public InvoiceVO getById(Long id) {
        OaInvoice invoice = invoiceMapper.selectById(id);
        return invoice != null ? convertToVO(invoice) : null;
    }

    @Override
    public Page<InvoiceVO> getPage(InvoiceQueryDTO queryDTO) {
        Page<OaInvoice> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<OaInvoice> wrapper = buildQueryWrapper(queryDTO);
        wrapper.orderByDesc(OaInvoice::getCreateTime);

        Page<OaInvoice> result = invoiceMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public InvoiceVO audit(Long userId, String userName, Long id, Integer status, String auditRemark) {
        OaInvoice invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw new BusinessException("发票不存在");
        }
        if (invoice.getStatus() != 0) {
            throw new BusinessException("发票已审核");
        }

        invoice.setStatus(status);
        invoice.setAuditBy(userId);
        invoice.setAuditByName(userName);
        invoice.setAuditTime(LocalDateTime.now());
        invoice.setAuditRemark(auditRemark);
        invoiceMapper.updateById(invoice);
        return convertToVO(invoice);
    }

    @Override
    public void export(InvoiceQueryDTO queryDTO, HttpServletResponse response) {
        try {
            LambdaQueryWrapper<OaInvoice> wrapper = buildQueryWrapper(queryDTO);
            wrapper.orderByDesc(OaInvoice::getCreateTime);
            List<OaInvoice> list = invoiceMapper.selectList(wrapper);

            // 创建Excel写入器
            ExcelWriter writer = ExcelUtil.getWriter(true);

            // 设置表头
            writer.addHeaderAlias("invoiceNo", "发票号码");
            writer.addHeaderAlias("invoiceCode", "发票代码");
            writer.addHeaderAlias("invoiceTypeName", "发票类型");
            writer.addHeaderAlias("invoiceTitle", "发票抬头");
            writer.addHeaderAlias("amount", "金额");
            writer.addHeaderAlias("taxAmount", "税额");
            writer.addHeaderAlias("totalAmount", "价税合计");
            writer.addHeaderAlias("invoiceDate", "开票日期");
            writer.addHeaderAlias("sellerName", "销方名称");
            writer.addHeaderAlias("sellerTaxNo", "销方税号");
            writer.addHeaderAlias("buyerName", "购方名称");
            writer.addHeaderAlias("buyerTaxNo", "购方税号");
            writer.addHeaderAlias("statusText", "状态");
            writer.addHeaderAlias("uploadByName", "上传人");
            writer.addHeaderAlias("createTime", "上传时间");

            // 转换数据
            List<InvoiceVO> voList = list.stream().map(this::convertToVO).toList();
            writer.write(voList, true);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
            String fileName = URLEncoder.encode("发票列表_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")), StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

            // 写出
            writer.flush(response.getOutputStream(), true);
            writer.close();
        } catch (IOException e) {
            log.error("导出发票列表失败", e);
            throw new BusinessException("导出失败");
        }
    }

    @Override
    public void batchDelete(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        for (Long id : ids) {
            OaInvoice invoice = invoiceMapper.selectById(id);
            if (invoice != null && invoice.getStatus() == 0) {
                // 删除文件
                if (StrUtil.isNotBlank(invoice.getFilePath())) {
                    FileUtil.del(invoice.getFilePath());
                }
                invoiceMapper.deleteById(id);
            }
        }
    }

    /**
     * 保存上传的文件
     */
    private String saveFile(MultipartFile file) {
        try {
            // 生成文件保存路径
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String fileName = IdUtil.simpleUUID() + getFileExtension(file.getOriginalFilename());
            String dirPath = uploadPath + datePath;

            // 创建目录
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 保存文件
            String filePath = dirPath + "/" + fileName;
            file.transferTo(new File(filePath));

            return filePath;
        } catch (IOException e) {
            log.error("保存文件失败", e);
            throw new BusinessException("文件保存失败");
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex > 0) {
            return fileName.substring(lastDotIndex);
        }
        return "";
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<OaInvoice> buildQueryWrapper(InvoiceQueryDTO queryDTO) {
        LambdaQueryWrapper<OaInvoice> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getStatus() != null) {
            wrapper.eq(OaInvoice::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getInvoiceType() != null) {
            wrapper.eq(OaInvoice::getInvoiceType, queryDTO.getInvoiceType());
        }
        if (StrUtil.isNotBlank(queryDTO.getInvoiceNo())) {
            wrapper.like(OaInvoice::getInvoiceNo, queryDTO.getInvoiceNo());
        }
        if (StrUtil.isNotBlank(queryDTO.getInvoiceCode())) {
            wrapper.like(OaInvoice::getInvoiceCode, queryDTO.getInvoiceCode());
        }
        if (StrUtil.isNotBlank(queryDTO.getSellerName())) {
            wrapper.like(OaInvoice::getSellerName, queryDTO.getSellerName());
        }
        if (StrUtil.isNotBlank(queryDTO.getBuyerName())) {
            wrapper.like(OaInvoice::getBuyerName, queryDTO.getBuyerName());
        }
        if (StrUtil.isNotBlank(queryDTO.getStartDate())) {
            wrapper.ge(OaInvoice::getInvoiceDate, LocalDate.parse(queryDTO.getStartDate()));
        }
        if (StrUtil.isNotBlank(queryDTO.getEndDate())) {
            wrapper.le(OaInvoice::getInvoiceDate, LocalDate.parse(queryDTO.getEndDate()));
        }
        if (StrUtil.isNotBlank(queryDTO.getMinAmount())) {
            wrapper.ge(OaInvoice::getTotalAmount, new BigDecimal(queryDTO.getMinAmount()));
        }
        if (StrUtil.isNotBlank(queryDTO.getMaxAmount())) {
            wrapper.le(OaInvoice::getTotalAmount, new BigDecimal(queryDTO.getMaxAmount()));
        }

        return wrapper;
    }

    /**
     * 复制DTO属性到Entity
     */
    private void copyDtoToEntity(InvoiceDTO dto, OaInvoice entity) {
        entity.setInvoiceNo(dto.getInvoiceNo());
        entity.setInvoiceCode(dto.getInvoiceCode());
        entity.setInvoiceType(dto.getInvoiceType());
        entity.setInvoiceTitle(dto.getInvoiceTitle());
        entity.setAmount(dto.getAmount());
        entity.setTaxAmount(dto.getTaxAmount() != null ? dto.getTaxAmount() : BigDecimal.ZERO);
        entity.setTotalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount() : dto.getAmount());
        entity.setInvoiceDate(dto.getInvoiceDate());
        entity.setSellerName(dto.getSellerName());
        entity.setSellerTaxNo(dto.getSellerTaxNo());
        entity.setSellerAddress(dto.getSellerAddress());
        entity.setSellerBank(dto.getSellerBank());
        entity.setBuyerName(dto.getBuyerName());
        entity.setBuyerTaxNo(dto.getBuyerTaxNo());
        entity.setBuyerAddress(dto.getBuyerAddress());
        entity.setBuyerBank(dto.getBuyerBank());
        entity.setCheckCode(dto.getCheckCode());
        entity.setProvince(dto.getProvince());
        entity.setCity(dto.getCity());
        entity.setFilePath(dto.getFilePath());
        entity.setRemark(dto.getRemark());
    }

    private Page<InvoiceVO> convertPage(Page<OaInvoice> page) {
        Page<InvoiceVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private InvoiceVO convertToVO(OaInvoice invoice) {
        InvoiceVO vo = new InvoiceVO();
        vo.setId(invoice.getId());
        vo.setInvoiceNo(invoice.getInvoiceNo());
        vo.setInvoiceCode(invoice.getInvoiceCode());
        vo.setInvoiceType(invoice.getInvoiceType());
        vo.setInvoiceTypeName(getInvoiceTypeName(invoice.getInvoiceType()));
        vo.setInvoiceTitle(invoice.getInvoiceTitle());
        vo.setAmount(invoice.getAmount());
        vo.setTaxAmount(invoice.getTaxAmount());
        vo.setTotalAmount(invoice.getTotalAmount());
        vo.setInvoiceDate(invoice.getInvoiceDate());
        vo.setSellerName(invoice.getSellerName());
        vo.setSellerTaxNo(invoice.getSellerTaxNo());
        vo.setSellerAddress(invoice.getSellerAddress());
        vo.setSellerBank(invoice.getSellerBank());
        vo.setBuyerName(invoice.getBuyerName());
        vo.setBuyerTaxNo(invoice.getBuyerTaxNo());
        vo.setBuyerAddress(invoice.getBuyerAddress());
        vo.setBuyerBank(invoice.getBuyerBank());
        vo.setCheckCode(invoice.getCheckCode());
        vo.setProvince(invoice.getProvince());
        vo.setCity(invoice.getCity());
        vo.setAttachment(invoice.getAttachment());
        vo.setFilePath(invoice.getFilePath());
        vo.setOcrStatus(invoice.getOcrStatus());
        vo.setOcrStatusText(getOcrStatusText(invoice.getOcrStatus()));
        vo.setOcrTime(invoice.getOcrTime());
        vo.setOcrError(invoice.getOcrError());
        vo.setStatus(invoice.getStatus());
        vo.setStatusText(getStatusText(invoice.getStatus()));
        vo.setRemark(invoice.getRemark());
        vo.setUploadBy(invoice.getUploadBy());
        vo.setUploadByName(invoice.getUploadByName());
        vo.setAuditBy(invoice.getAuditBy());
        vo.setAuditByName(invoice.getAuditByName());
        vo.setAuditTime(invoice.getAuditTime());
        vo.setAuditRemark(invoice.getAuditRemark());
        vo.setCreateTime(invoice.getCreateTime());

        // 如果uploadByName为空，从用户表获取
        if (StrUtil.isBlank(vo.getUploadByName()) && invoice.getUploadBy() != null) {
            SysUser uploader = userMapper.selectById(invoice.getUploadBy());
            if (uploader != null) {
                vo.setUploadByName(uploader.getRealName());
            }
        }

        // 如果auditByName为空，从用户表获取
        if (StrUtil.isBlank(vo.getAuditByName()) && invoice.getAuditBy() != null) {
            SysUser auditor = userMapper.selectById(invoice.getAuditBy());
            if (auditor != null) {
                vo.setAuditByName(auditor.getRealName());
            }
        }

        return vo;
    }

    private String getInvoiceTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1:
                return "增值税专用发票";
            case 2:
                return "增值税普通发票";
            case 3:
                return "电子发票";
            case 4:
                return "机动车发票";
            case 5:
                return "火车票";
            case 6:
                return "出租车票";
            case 7:
                return "定额发票";
            default:
                return "其他";
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) return "待审核";
        switch (status) {
            case 0:
                return "待审核";
            case 1:
                return "已审核";
            case 2:
                return "已归档";
            default:
                return "待审核";
        }
    }

    private String getOcrStatusText(Integer ocrStatus) {
        if (ocrStatus == null) return "未识别";
        switch (ocrStatus) {
            case 0:
                return "未识别";
            case 1:
                return "识别成功";
            case 2:
                return "识别失败";
            default:
                return "未识别";
        }
    }
}
