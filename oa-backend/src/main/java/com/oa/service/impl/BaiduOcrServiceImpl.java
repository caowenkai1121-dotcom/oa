package com.oa.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.oa.service.OcrService;
import com.oa.vo.OcrResultVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 百度OCR服务实现
 * 使用百度智能云文字识别API进行发票识别
 */
@Slf4j
@Service
public class BaiduOcrServiceImpl implements OcrService {

    @Value("${ocr.baidu.enabled:false}")
    private boolean baiduOcrEnabled;

    @Value("${ocr.baidu.api-key:}")
    private String apiKey;

    @Value("${ocr.baidu.secret-key:}")
    private String secretKey;

    @Value("${ocr.baidu.access-token-url:https://aip.baidubce.com/oauth/2.0/token}")
    private String accessTokenUrl;

    @Value("${ocr.baidu.invoice-url:https://aip.baidubce.com/rest/2.0/ocr/v1/vat_invoice}")
    private String invoiceOcrUrl;

    @Value("${ocr.local.enabled:true}")
    private boolean localOcrEnabled;

    // 缓存的access token
    private String cachedAccessToken;
    private long tokenExpireTime;

    @Override
    public OcrResultVO recognizeInvoice(MultipartFile file) {
        OcrResultVO result = new OcrResultVO();
        try {
            log.info("开始处理发票文件: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());

            byte[] fileBytes = file.getBytes();
            String fileExtension = getFileExtension(file.getOriginalFilename());
            log.info("文件扩展名: {}", fileExtension);

            String base64Image;

            // 根据文件类型处理
            if (isPdfFile(fileExtension)) {
                log.info("检测到PDF文件，开始转换为图片...");
                base64Image = pdfToBase64Image(fileBytes);
                if (base64Image == null) {
                    log.error("PDF转图片失败");
                    result.setSuccess(false);
                    result.setErrorMessage("无法解析PDF文件，请确保文件格式正确。提示：请上传标准的PDF发票文件。");
                    return result;
                }
                log.info("PDF转图片成功，图片大小: {} bytes", Base64.getDecoder().decode(base64Image).length);
            } else if (isImageFile(fileExtension)) {
                log.info("检测到图片文件，直接处理...");
                base64Image = Base64.getEncoder().encodeToString(fileBytes);
            } else {
                log.error("不支持的文件类型: {}", fileExtension);
                result.setSuccess(false);
                result.setErrorMessage("不支持的文件格式，请上传 PDF、PNG、JPG 格式的发票文件");
                return result;
            }

            return recognizeFromBase64(base64Image);
        } catch (Exception e) {
            log.error("OCR识别失败", e);
            result.setSuccess(false);
            result.setErrorMessage("OCR识别失败: " + e.getMessage());
            return result;
        }
    }

    @Override
    public OcrResultVO recognizeInvoice(String filePath) {
        OcrResultVO result = new OcrResultVO();
        try {
            log.info("开始处理文件: {}", filePath);
            byte[] fileBytes = FileUtil.readBytes(filePath);
            String fileExtension = getFileExtension(filePath);

            String base64Image;
            if (isPdfFile(fileExtension)) {
                base64Image = pdfToBase64Image(fileBytes);
                if (base64Image == null) {
                    result.setSuccess(false);
                    result.setErrorMessage("无法解析PDF文件");
                    return result;
                }
            } else {
                base64Image = Base64.getEncoder().encodeToString(fileBytes);
            }

            return recognizeFromBase64(base64Image);
        } catch (Exception e) {
            log.error("OCR识别失败", e);
            result.setSuccess(false);
            result.setErrorMessage("OCR识别失败: " + e.getMessage());
            return result;
        }
    }

    @Override
    public OcrResultVO recognizeInvoiceImage(MultipartFile file) {
        OcrResultVO result = new OcrResultVO();
        try {
            String base64Image = Base64.getEncoder().encodeToString(file.getBytes());
            return recognizeFromBase64(base64Image);
        } catch (Exception e) {
            log.error("OCR识别失败", e);
            result.setSuccess(false);
            result.setErrorMessage("OCR识别失败: " + e.getMessage());
            return result;
        }
    }

    @Override
    public OcrResultVO recognizeInvoiceImage(String filePath) {
        OcrResultVO result = new OcrResultVO();
        try {
            byte[] fileBytes = FileUtil.readBytes(filePath);
            String base64Image = Base64.getEncoder().encodeToString(fileBytes);
            return recognizeFromBase64(base64Image);
        } catch (Exception e) {
            log.error("OCR识别失败", e);
            result.setSuccess(false);
            result.setErrorMessage("OCR识别失败: " + e.getMessage());
            return result;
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
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }

    /**
     * 判断是否为PDF文件
     */
    private boolean isPdfFile(String extension) {
        return "pdf".equalsIgnoreCase(extension);
    }

    /**
     * 判断是否为图片文件
     */
    private boolean isImageFile(String extension) {
        return "png".equalsIgnoreCase(extension)
            || "jpg".equalsIgnoreCase(extension)
            || "jpeg".equalsIgnoreCase(extension)
            || "bmp".equalsIgnoreCase(extension)
            || "gif".equalsIgnoreCase(extension);
    }

    /**
     * 将PDF转换为Base64编码的图片
     */
    private String pdfToBase64Image(byte[] pdfBytes) {
        Path tempFile = null;
        try {
            log.info("开始PDF转换，数据大小: {} bytes", pdfBytes.length);

            // 创建临时文件
            tempFile = Files.createTempFile("invoice_", ".pdf");
            Files.write(tempFile, pdfBytes);
            log.info("临时文件创建成功: {}", tempFile);

            // 加载PDF文档
            try (PDDocument document = PDDocument.load(tempFile.toFile())) {
                int pageCount = document.getNumberOfPages();
                log.info("PDF加载成功，页数: {}", pageCount);

                if (pageCount == 0) {
                    log.error("PDF文件没有页面");
                    return null;
                }

                PDFRenderer renderer = new PDFRenderer(document);
                // 渲染第一页为图片，DPI设置为150
                log.info("开始渲染PDF第一页...");
                BufferedImage image = renderer.renderImageWithDPI(0, 150);
                log.info("PDF渲染成功，图片尺寸: {}x{}", image.getWidth(), image.getHeight());

                // 转换为Base64
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                boolean writeSuccess = ImageIO.write(image, "PNG", baos);
                if (!writeSuccess) {
                    log.error("图片写入失败");
                    return null;
                }

                byte[] imageBytes = baos.toByteArray();
                log.info("图片转换成功，大小: {} bytes", imageBytes.length);

                return Base64.getEncoder().encodeToString(imageBytes);
            }
        } catch (Exception e) {
            log.error("PDF转换图片失败", e);

            // 尝试直接作为图片处理
            try {
                log.info("尝试直接解析为图片...");
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(pdfBytes));
                if (image != null) {
                    log.info("直接解析图片成功，尺寸: {}x{}", image.getWidth(), image.getHeight());
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(image, "PNG", baos);
                    return Base64.getEncoder().encodeToString(baos.toByteArray());
                }
            } catch (IOException ex) {
                log.error("直接图片解析也失败", ex);
            }
            return null;
        } finally {
            // 清理临时文件
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                    log.info("临时文件已删除");
                } catch (IOException e) {
                    log.warn("删除临时文件失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 使用百度OCR识别Base64编码的图片
     */
    private OcrResultVO recognizeFromBase64(String base64Image) {
        OcrResultVO result = new OcrResultVO();

        // 优先使用百度OCR
        if (baiduOcrEnabled && StrUtil.isNotBlank(apiKey) && StrUtil.isNotBlank(secretKey)) {
            log.info("使用百度OCR进行识别...");
            try {
                return baiduOcrRecognize(base64Image);
            } catch (Exception e) {
                log.error("百度OCR识别失败", e);
                result.setSuccess(false);
                result.setErrorMessage("百度OCR识别失败: " + e.getMessage());
                return result;
            }
        }

        // 使用本地规则识别（备选方案）
        if (localOcrEnabled) {
            log.info("百度OCR未启用，使用本地识别...");
            return localOcrRecognize();
        }

        result.setSuccess(false);
        result.setErrorMessage("未配置OCR服务，请在application.yml中配置百度OCR");
        return result;
    }

    /**
     * 百度OCR识别
     */
    private OcrResultVO baiduOcrRecognize(String base64Image) {
        OcrResultVO result = new OcrResultVO();

        try {
            String accessToken = getAccessToken();
            if (StrUtil.isBlank(accessToken)) {
                log.error("获取百度OCR访问令牌失败");
                result.setSuccess(false);
                result.setErrorMessage("获取百度OCR访问令牌失败，请检查API Key和Secret Key配置");
                return result;
            }

            log.info("获取AccessToken成功，开始调用百度OCR接口...");

            // 调用增值税发票识别接口
            String url = invoiceOcrUrl + "?access_token=" + accessToken;

            // 百度OCR API需要application/x-www-form-urlencoded格式
            // 使用自定义请求，设置正确的Content-Type
            cn.hutool.http.HttpRequest request = cn.hutool.http.HttpRequest.post(url)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .form("image", base64Image)
                    .form("accuracy", "high");

            cn.hutool.http.HttpResponse httpResponse = request.execute();
            String response = httpResponse.body();
            log.info("百度OCR响应状态码: {}", httpResponse.getStatus());
            log.info("百度OCR响应长度: {} bytes", response.length());
            log.info("百度OCR响应内容: {}", response.length() > 1000 ? response.substring(0, 1000) + "..." : response);

            JSONObject json = JSONUtil.parseObj(response);

            // 解析识别结果
            if (json.containsKey("error_code")) {
                String errorCode = json.getStr("error_code");
                String errorMsg = json.getStr("error_msg");
                log.error("百度OCR返回错误: {} - {}", errorCode, errorMsg);
                result.setSuccess(false);
                result.setErrorMessage("百度OCR错误: " + errorMsg);
                return result;
            }

            JSONObject wordsResult = json.getJSONObject("words_result");
            if (wordsResult == null || wordsResult.isEmpty()) {
                log.warn("未识别到发票信息");
                result.setSuccess(false);
                result.setErrorMessage("未识别到发票信息，请确保上传的是清晰的增值税发票");
                return result;
            }

            log.info("识别成功，开始解析结果...");

            // 提取发票信息
            result.setSuccess(true);
            result.setInvoiceNo(getWords(wordsResult, "InvoiceNum"));
            result.setInvoiceCode(getWords(wordsResult, "InvoiceCode"));
            LocalDate invoiceDate = parseDate(getWords(wordsResult, "InvoiceDate"));
            result.setInvoiceDate(invoiceDate);
            // 格式化日期字符串为标准格式，便于前端传输
            if (invoiceDate != null) {
                result.setInvoiceDateStr(invoiceDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            result.setAmount(parseAmount(getWords(wordsResult, "TotalAmount")));
            result.setTaxAmount(parseAmount(getWords(wordsResult, "TotalTax")));
            result.setTotalAmount(parseAmount(getWords(wordsResult, "AmountInFiguers")));
            result.setSellerName(getWords(wordsResult, "SellerName"));
            result.setSellerTaxNo(getWords(wordsResult, "SellerRegisterNum"));
            result.setSellerAddress(getWords(wordsResult, "SellerAddress"));
            result.setSellerBank(getWords(wordsResult, "SellerBank"));
            result.setBuyerName(getWords(wordsResult, "PurchaserName"));
            result.setBuyerTaxNo(getWords(wordsResult, "PurchaserRegisterNum"));
            result.setBuyerAddress(getWords(wordsResult, "PurchaserAddress"));
            result.setBuyerBank(getWords(wordsResult, "PurchaserBank"));
            result.setCheckCode(getWords(wordsResult, "CheckCode"));

            // 发票抬头默认使用购方名称
            result.setInvoiceTitle(result.getBuyerName());

            // 根据发票类型代码确定发票类型
            String invoiceTypeCode = result.getInvoiceCode();
            result.setInvoiceType(parseInvoiceType(invoiceTypeCode));
            result.setInvoiceTypeName(getInvoiceTypeName(result.getInvoiceType()));

            log.info("发票识别成功: 发票号码={}, 金额={}", result.getInvoiceNo(), result.getTotalAmount());
            return result;
        } catch (Exception e) {
            log.error("百度OCR识别异常", e);
            result.setSuccess(false);
            result.setErrorMessage("百度OCR识别异常: " + e.getMessage());
            return result;
        }
    }

    /**
     * 本地规则识别（简化版，用于测试或百度OCR不可用时）
     */
    private OcrResultVO localOcrRecognize() {
        OcrResultVO result = new OcrResultVO();
        result.setSuccess(false);
        result.setErrorMessage("本地OCR服务暂不可用，请配置百度OCR服务进行发票识别。" +
                "配置方法：在application.yml中设置 ocr.baidu.enabled=true 并填写 api-key 和 secret-key");
        return result;
    }

    /**
     * 获取百度OCR访问令牌
     */
    private String getAccessToken() {
        // 检查缓存的token是否有效
        if (StrUtil.isNotBlank(cachedAccessToken) && System.currentTimeMillis() < tokenExpireTime) {
            log.debug("使用缓存的AccessToken");
            return cachedAccessToken;
        }

        try {
            log.info("请求新的百度OCR AccessToken...");
            Map<String, Object> params = new HashMap<>();
            params.put("grant_type", "client_credentials");
            params.put("client_id", apiKey);
            params.put("client_secret", secretKey);

            String response = HttpUtil.post(accessTokenUrl, params);
            JSONObject json = JSONUtil.parseObj(response);

            if (json.containsKey("access_token")) {
                cachedAccessToken = json.getStr("access_token");
                // token有效期通常为30天，这里设置为提前1天过期
                int expiresIn = json.getInt("expires_in", 2592000);
                tokenExpireTime = System.currentTimeMillis() + (expiresIn - 86400) * 1000L;
                log.info("AccessToken获取成功，有效期: {}秒", expiresIn);
                return cachedAccessToken;
            } else {
                log.error("AccessToken响应中缺少access_token: {}", response);
            }
        } catch (Exception e) {
            log.error("获取百度OCR访问令牌失败", e);
        }

        return null;
    }

    /**
     * 从识别结果中获取指定字段的文字
     * 百度OCR返回的格式可能是：
     * 1. {"key": {"word": "value"}} - 增值税发票格式
     * 2. {"key": "value"} - 电子发票格式
     */
    private String getWords(JSONObject wordsResult, String key) {
        Object value = wordsResult.get(key);
        if (value == null) {
            return "";
        }

        // 如果是字符串，直接返回
        if (value instanceof String) {
            return (String) value;
        }

        // 如果是JSONObject，尝试获取word字段
        if (value instanceof JSONObject) {
            JSONObject field = (JSONObject) value;
            return field.getStr("word", "");
        }

        // 其他情况，转为字符串
        return value.toString();
    }

    /**
     * 解析日期字符串
     */
    private LocalDate parseDate(String dateStr) {
        if (StrUtil.isBlank(dateStr)) {
            return null;
        }
        try {
            dateStr = dateStr.trim();
            DateTimeFormatter[] formatters = {
                    DateTimeFormatter.ofPattern("yyyy年MM月dd日"),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                    DateTimeFormatter.ofPattern("yyyy/MM/dd"),
                    DateTimeFormatter.ofPattern("yyyyMMdd")
            };
            for (DateTimeFormatter formatter : formatters) {
                try {
                    return LocalDate.parse(dateStr, formatter);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            log.warn("日期解析失败: {}", dateStr);
        }
        return null;
    }

    /**
     * 解析金额字符串
     */
    private BigDecimal parseAmount(String amountStr) {
        if (StrUtil.isBlank(amountStr)) {
            return BigDecimal.ZERO;
        }
        try {
            String cleaned = amountStr.replaceAll("[^0-9.-]", "");
            if (StrUtil.isBlank(cleaned)) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(cleaned);
        } catch (Exception e) {
            log.warn("金额解析失败: {}", amountStr);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 根据发票代码解析发票类型
     */
    private Integer parseInvoiceType(String invoiceCode) {
        if (StrUtil.isBlank(invoiceCode)) {
            return 2; // 默认普通发票
        }
        if (invoiceCode.length() == 12) {
            return 3; // 电子发票
        }
        return 2;
    }

    /**
     * 获取发票类型名称
     */
    private String getInvoiceTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "增值税专用发票";
            case 2: return "增值税普通发票";
            case 3: return "电子发票";
            case 4: return "机动车发票";
            case 5: return "火车票";
            case 6: return "出租车票";
            case 7: return "定额发票";
            default: return "其他";
        }
    }
}
