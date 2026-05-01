package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.InvoiceDTO;
import com.oa.dto.InvoiceQueryDTO;
import com.oa.exception.BusinessException;
import com.oa.vo.InvoiceVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 发票服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaInvoiceServiceTest {

    @Autowired
    private OaInvoiceService invoiceService;

    private static final Long ADMIN_USER_ID = 1L;
    private static final String ADMIN_USER_NAME = "系统管理员";

    private InvoiceDTO createTestInvoiceDTO() {
        InvoiceDTO dto = new InvoiceDTO();
        dto.setInvoiceNo("INV" + System.currentTimeMillis());
        dto.setInvoiceCode("1100201130");
        dto.setInvoiceType(1); // 增值税专用发票
        dto.setInvoiceTitle("测试公司");
        dto.setAmount(new BigDecimal("10000.00"));
        dto.setTaxAmount(new BigDecimal("1300.00"));
        dto.setTotalAmount(new BigDecimal("11300.00"));
        dto.setInvoiceDate(LocalDate.now());
        dto.setSellerName("销方公司");
        dto.setSellerTaxNo("91110000000000000X");
        dto.setBuyerName("购方公司");
        dto.setBuyerTaxNo("91110000000000001Y");
        dto.setRemark("测试发票");
        return dto;
    }

    @Test
    @DisplayName("测试创建发票")
    void testCreate() {
        InvoiceDTO dto = createTestInvoiceDTO();

        InvoiceVO vo = invoiceService.save(ADMIN_USER_ID, ADMIN_USER_NAME, dto);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getId(), "ID should be generated");
        assertEquals(dto.getInvoiceNo(), vo.getInvoiceNo(), "Invoice no should match");
        assertEquals(0, vo.getStatus(), "Initial status should be pending");
    }

    @Test
    @DisplayName("测试更新发票")
    void testUpdate() {
        // 先创建发票
        InvoiceVO created = invoiceService.save(ADMIN_USER_ID, ADMIN_USER_NAME, createTestInvoiceDTO());

        // 更新发票
        InvoiceDTO updateDto = new InvoiceDTO();
        updateDto.setId(created.getId());
        updateDto.setInvoiceNo(created.getInvoiceNo());
        updateDto.setInvoiceCode("1100201131");
        updateDto.setInvoiceType(2); // 增值税普通发票
        updateDto.setInvoiceTitle("更新后的公司");
        updateDto.setAmount(new BigDecimal("15000.00"));
        updateDto.setTaxAmount(new BigDecimal("1950.00"));
        updateDto.setTotalAmount(new BigDecimal("16950.00"));
        updateDto.setInvoiceDate(LocalDate.now());

        InvoiceVO updated = invoiceService.update(ADMIN_USER_ID, updateDto);

        assertEquals(2, updated.getInvoiceType(), "Invoice type should be updated");
        assertEquals(new BigDecimal("15000.00"), updated.getAmount(), "Amount should be updated");
    }

    @Test
    @DisplayName("测试删除发票")
    void testDelete() {
        // 先创建发票
        InvoiceVO created = invoiceService.save(ADMIN_USER_ID, ADMIN_USER_NAME, createTestInvoiceDTO());

        // 删除发票
        invoiceService.delete(ADMIN_USER_ID, created.getId());

        // 验证删除
        InvoiceVO deleted = invoiceService.getById(created.getId());
        assertNull(deleted, "Invoice should be deleted");
    }

    @Test
    @DisplayName("测试根据ID获取发票")
    void testGetById() {
        // 先创建发票
        InvoiceVO created = invoiceService.save(ADMIN_USER_ID, ADMIN_USER_NAME, createTestInvoiceDTO());

        // 查询发票
        InvoiceVO found = invoiceService.getById(created.getId());

        assertNotNull(found, "Should be found");
        assertEquals(created.getId(), found.getId(), "ID should match");
    }

    @Test
    @DisplayName("测试分页查询发票列表")
    void testGetPage() {
        InvoiceQueryDTO queryDTO = new InvoiceQueryDTO();
        queryDTO.setPageNum(1);
        queryDTO.setPageSize(10);

        Page<InvoiceVO> page = invoiceService.getPage(queryDTO);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试审核发票")
    void testAudit() {
        // 先创建发票
        InvoiceVO created = invoiceService.save(ADMIN_USER_ID, ADMIN_USER_NAME, createTestInvoiceDTO());
        assertEquals(0, created.getStatus(), "Initial status should be pending");

        // 审核通过
        InvoiceVO audited = invoiceService.audit(ADMIN_USER_ID, ADMIN_USER_NAME, created.getId(), 1, "审核通过");

        assertEquals(1, audited.getStatus(), "Status should be approved");
        assertNotNull(audited.getAuditTime(), "Audit time should be set");
    }

    @Test
    @DisplayName("测试删除已审核发票应抛出异常")
    void testDeleteAuditedInvoice() {
        // 先创建发票
        InvoiceVO created = invoiceService.save(ADMIN_USER_ID, ADMIN_USER_NAME, createTestInvoiceDTO());

        // 审核发票
        invoiceService.audit(ADMIN_USER_ID, ADMIN_USER_NAME, created.getId(), 1, "审核通过");

        // 尝试删除应抛出异常
        assertThrows(BusinessException.class, () -> {
            invoiceService.delete(ADMIN_USER_ID, created.getId());
        }, "Should throw exception when deleting audited invoice");
    }

    @Test
    @DisplayName("测试更新已审核发票应抛出异常")
    void testUpdateAuditedInvoice() {
        // 先创建发票
        InvoiceVO created = invoiceService.save(ADMIN_USER_ID, ADMIN_USER_NAME, createTestInvoiceDTO());

        // 审核发票
        invoiceService.audit(ADMIN_USER_ID, ADMIN_USER_NAME, created.getId(), 1, "审核通过");

        // 尝试更新应抛出异常
        InvoiceDTO updateDto = new InvoiceDTO();
        updateDto.setId(created.getId());
        updateDto.setAmount(new BigDecimal("20000.00"));

        assertThrows(BusinessException.class, () -> {
            invoiceService.update(ADMIN_USER_ID, updateDto);
        }, "Should throw exception when updating audited invoice");
    }
}
