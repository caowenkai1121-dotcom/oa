package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.LedgerDTO;
import com.oa.vo.LedgerVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 台账服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaLedgerServiceTest {

    @Autowired
    private OaLedgerService ledgerService;

    private static final Long ADMIN_USER_ID = 1L;

    private LedgerDTO createTestLedgerDTO(int businessType) {
        LedgerDTO dto = new LedgerDTO();
        dto.setBusinessDate(LocalDate.now());
        dto.setBusinessType(businessType); // 1=收入, 2=支出
        dto.setCategory(businessType == 1 ? "销售收入" : "办公费");
        dto.setSummary("测试台账记录");
        dto.setAmount(new BigDecimal("10000.00"));
        dto.setCounterparty("测试对方单位");
        dto.setRefNo("REF" + System.currentTimeMillis());
        dto.setRemark("测试备注");
        return dto;
    }

    @Test
    @DisplayName("测试创建收入台账")
    void testCreateIncome() {
        LedgerDTO dto = createTestLedgerDTO(1);

        LedgerVO vo = ledgerService.create(ADMIN_USER_ID, dto);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getId(), "ID should be generated");
        assertEquals(1, vo.getBusinessType(), "Business type should be income");
        assertEquals(new BigDecimal("10000.00"), vo.getAmount(), "Amount should match");
    }

    @Test
    @DisplayName("测试创建支出台账")
    void testCreateExpense() {
        LedgerDTO dto = createTestLedgerDTO(2);

        LedgerVO vo = ledgerService.create(ADMIN_USER_ID, dto);

        assertNotNull(vo, "VO should not be null");
        assertEquals(2, vo.getBusinessType(), "Business type should be expense");
    }

    @Test
    @DisplayName("测试更新台账")
    void testUpdate() {
        // 先创建台账
        LedgerVO created = ledgerService.create(ADMIN_USER_ID, createTestLedgerDTO(1));

        // 更新台账
        LedgerDTO updateDto = new LedgerDTO();
        updateDto.setId(created.getId());
        updateDto.setBusinessDate(LocalDate.now());
        updateDto.setBusinessType(1);
        updateDto.setCategory("服务收入");
        updateDto.setSummary("更新后的摘要");
        updateDto.setAmount(new BigDecimal("15000.00"));

        LedgerVO updated = ledgerService.update(ADMIN_USER_ID, updateDto);

        assertEquals("服务收入", updated.getCategory(), "Category should be updated");
        assertEquals(new BigDecimal("15000.00"), updated.getAmount(), "Amount should be updated");
    }

    @Test
    @DisplayName("测试删除台账")
    void testDelete() {
        // 先创建台账
        LedgerVO created = ledgerService.create(ADMIN_USER_ID, createTestLedgerDTO(1));

        // 删除台账
        ledgerService.delete(created.getId());

        // 验证删除
        LedgerVO deleted = ledgerService.getById(created.getId());
        assertNull(deleted, "Ledger should be deleted");
    }

    @Test
    @DisplayName("测试根据ID获取台账")
    void testGetById() {
        // 先创建台账
        LedgerVO created = ledgerService.create(ADMIN_USER_ID, createTestLedgerDTO(1));

        // 查询台账
        LedgerVO found = ledgerService.getById(created.getId());

        assertNotNull(found, "Should be found");
        assertEquals(created.getId(), found.getId(), "ID should match");
    }

    @Test
    @DisplayName("测试分页查询台账列表")
    void testGetPage() {
        Page<LedgerVO> page = ledgerService.getPage(1, 10, null, null, null, null);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试按类型筛选台账")
    void testGetPageByType() {
        // 创建收入记录
        ledgerService.create(ADMIN_USER_ID, createTestLedgerDTO(1));

        // 按收入类型筛选
        Page<LedgerVO> page = ledgerService.getPage(1, 10, 1, null, null, null);

        assertNotNull(page, "Page should not be null");
        // 验证所有记录都是收入类型
        for (LedgerVO vo : page.getRecords()) {
            assertEquals(1, vo.getBusinessType(), "Should be income type");
        }
    }

    @Test
    @DisplayName("测试获取收支统计")
    void testGetStatistics() {
        // 创建一些测试数据
        ledgerService.create(ADMIN_USER_ID, createTestLedgerDTO(1)); // 收入
        ledgerService.create(ADMIN_USER_ID, createTestLedgerDTO(2)); // 支出

        Map<String, BigDecimal> statistics = ledgerService.getStatistics(null, null);

        assertNotNull(statistics, "Statistics should not be null");
        assertNotNull(statistics.get("totalIncome"), "Total income should exist");
        assertNotNull(statistics.get("totalExpense"), "Total expense should exist");
        assertNotNull(statistics.get("balance"), "Balance should exist");
    }

    @Test
    @DisplayName("测试按日期范围获取统计")
    void testGetStatisticsByDateRange() {
        LocalDate start = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now();

        Map<String, BigDecimal> statistics = ledgerService.getStatistics(start, end);

        assertNotNull(statistics, "Statistics should not be null");
    }
}
