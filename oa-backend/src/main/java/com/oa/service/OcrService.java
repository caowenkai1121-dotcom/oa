package com.oa.service;

import com.oa.vo.OcrResultVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

/**
 * OCR识别服务接口
 */
public interface OcrService {

    /**
     * 识别发票PDF文件
     * @param file 上传的PDF文件
     * @return OCR识别结果
     */
    OcrResultVO recognizeInvoice(MultipartFile file);

    /**
     * 识别发票PDF文件（通过文件路径）
     * @param filePath 文件路径
     * @return OCR识别结果
     */
    OcrResultVO recognizeInvoice(String filePath);

    /**
     * 识别发票图片
     * @param file 上传的图片文件
     * @return OCR识别结果
     */
    OcrResultVO recognizeInvoiceImage(MultipartFile file);

    /**
     * 识别发票图片（通过文件路径）
     * @param filePath 图片文件路径
     * @return OCR识别结果
     */
    OcrResultVO recognizeInvoiceImage(String filePath);
}
