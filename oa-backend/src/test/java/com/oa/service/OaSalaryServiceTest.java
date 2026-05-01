package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.SalaryDTO;
import com.oa.entity.OaSalary;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaSalaryMapper;
import com.oa.vo.SalaryVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 薪资服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaSalaryServiceTest {

    @Autowired
    private OaSalaryService salaryService;

    @Autowired
    private OaSalaryMapper salaryMapper;

    private static final Long ADMIN_USER_ID = 1L;

    private int uniqueMonthOffset = 1;

    private SalaryDTO createTestSalaryDTO() {
        // 使用递增的偏移量确保每次调用都有唯一的月份
        int targetMonth = LocalDate.now().getMonthValue() - uniqueMonthOffset;
        int targetYear = LocalDate.now().getYear();
        if (targetMonth <= 0) {
            targetMonth += 12;
            targetYear -= 1;
        }
        uniqueMonthOffset++;

        SalaryDTO dto = new SalaryDTO();
        dto.setUserId(ADMIN_USER_ID);
        dto.setYear(targetYear);
        dto.setMonth(targetMonth);
        dto.setBaseSalary(new BigDecimal("10000"));
        dto.setPerformanceSalary(new BigDecimal("2000"));
        dto.setOvertimePay(new BigDecimal("500"));
        dto.setBonus(new BigDecimal("1000"));
        dto.setAllowance(new BigDecimal("500"));
        dto.setSocialInsurance(new BigDecimal("1500"));
        dto.setHousingFund(new BigDecimal("1200"));
        dto.setIncomeTax(new BigDecimal("300"));
        dto.setOtherDeduct(BigDecimal.ZERO);
        dto.setRemark("测试薪资");
        return dto;
    }

    @BeforeEach
    void setup() {
        uniqueMonthOffset = ThreadLocalRandom.current().nextInt(1, 12);
    }

    @Test
    @DisplayName("测试创建薪资记录")
    void testCreate() {
        // 使用唯一的月份
        SalaryDTO dto = createTestSalaryDTO();

        // 先删除该月份可能存在的记录
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, dto.getUserId())
                .eq(OaSalary::getYear, dto.getYear())
                .eq(OaSalary::getMonth, dto.getMonth());
        salaryMapper.delete(wrapper);

        SalaryVO vo = salaryService.create(ADMIN_USER_ID, dto);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getId(), "ID should be generated");
        assertEquals(dto.getBaseSalary(), vo.getBaseSalary(), "Base salary should match");
        assertEquals(0, vo.getStatus(), "Initial status should be 0");
        // 验证实发工资计算
        BigDecimal expected = new BigDecimal("10000").add(new BigDecimal("2000")).add(new BigDecimal("500"))
                .add(new BigDecimal("1000")).add(new BigDecimal("500"))
                .subtract(new BigDecimal("1500")).subtract(new BigDecimal("1200")).subtract(new BigDecimal("300"));
        assertEquals(expected, vo.getActualSalary(), "Actual salary should be calculated correctly");
    }

    @Test
    @DisplayName("测试更新薪资记录")
    void testUpdate() {
        // 先创建薪资记录
        SalaryDTO createDto = createTestSalaryDTO();

        // 先删除该月份可能存在的记录
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, createDto.getUserId())
                .eq(OaSalary::getYear, createDto.getYear())
                .eq(OaSalary::getMonth, createDto.getMonth());
        salaryMapper.delete(wrapper);

        SalaryVO created = salaryService.create(ADMIN_USER_ID, createDto);

        // 更新薪资记录
        SalaryDTO updateDto = new SalaryDTO();
        updateDto.setId(created.getId());
        updateDto.setBaseSalary(new BigDecimal("12000"));
        updateDto.setPerformanceSalary(new BigDecimal("3000"));
        updateDto.setSocialInsurance(new BigDecimal("1800"));
        updateDto.setHousingFund(new BigDecimal("1500"));
        updateDto.setIncomeTax(new BigDecimal("500"));

        SalaryVO updated = salaryService.update(ADMIN_USER_ID, updateDto);

        assertEquals(new BigDecimal("12000"), updated.getBaseSalary(), "Base salary should be updated");
        assertEquals(new BigDecimal("3000"), updated.getPerformanceSalary(), "Performance salary should be updated");
    }

    @Test
    @DisplayName("测试删除薪资记录")
    void testDelete() {
        // 先创建薪资记录
        SalaryDTO dto = createTestSalaryDTO();

        // 先删除该月份可能存在的记录
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, dto.getUserId())
                .eq(OaSalary::getYear, dto.getYear())
                .eq(OaSalary::getMonth, dto.getMonth());
        salaryMapper.delete(wrapper);

        SalaryVO created = salaryService.create(ADMIN_USER_ID, dto);

        // 删除薪资记录
        salaryService.delete(ADMIN_USER_ID, created.getId());

        // 验证删除
        SalaryVO deleted = salaryService.getById(created.getId());
        assertNull(deleted, "Salary record should be deleted");
    }

    @Test
    @DisplayName("测试根据ID获取薪资记录")
    void testGetById() {
        // 先创建薪资记录
        SalaryDTO dto = createTestSalaryDTO();

        // 先删除该月份可能存在的记录
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, dto.getUserId())
                .eq(OaSalary::getYear, dto.getYear())
                .eq(OaSalary::getMonth, dto.getMonth());
        salaryMapper.delete(wrapper);

        SalaryVO created = salaryService.create(ADMIN_USER_ID, dto);

        // 查询薪资记录
        SalaryVO found = salaryService.getById(created.getId());

        assertNotNull(found, "Should be found");
        assertEquals(created.getId(), found.getId(), "ID should match");
    }

    @Test
    @DisplayName("测试分页查询薪资列表")
    void testGetPage() {
        Page<SalaryVO> page = salaryService.getPage(1, 10, null, null, null);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试获取我的薪资列表")
    void testGetMySalary() {
        Page<SalaryVO> page = salaryService.getMySalary(ADMIN_USER_ID, 1, 10, null, null);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试发放薪资")
    void testPublish() {
        // 先创建薪资记录
        SalaryDTO dto = createTestSalaryDTO();

        // 先删除该月份可能存在的记录
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, dto.getUserId())
                .eq(OaSalary::getYear, dto.getYear())
                .eq(OaSalary::getMonth, dto.getMonth());
        salaryMapper.delete(wrapper);

        SalaryVO created = salaryService.create(ADMIN_USER_ID, dto);
        assertEquals(0, created.getStatus(), "Initial status should be 0");

        // 发放薪资
        salaryService.publish(ADMIN_USER_ID, created.getId());

        // 验证状态
        SalaryVO published = salaryService.getById(created.getId());
        assertEquals(1, published.getStatus(), "Status should be published");
    }

    @Test
    @DisplayName("测试发放已发放的薪资应抛出异常")
    void testPublishAlreadyPublished() {
        // 先创建薪资记录
        SalaryDTO dto = createTestSalaryDTO();

        // 先删除该月份可能存在的记录
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, dto.getUserId())
                .eq(OaSalary::getYear, dto.getYear())
                .eq(OaSalary::getMonth, dto.getMonth());
        salaryMapper.delete(wrapper);

        SalaryVO created = salaryService.create(ADMIN_USER_ID, dto);

        // 发放薪资
        salaryService.publish(ADMIN_USER_ID, created.getId());

        // 再次发放应抛出异常
        assertThrows(BusinessException.class, () -> {
            salaryService.publish(ADMIN_USER_ID, created.getId());
        }, "Should throw exception when publishing already published salary");
    }

    @Test
    @DisplayName("测试重复创建相同月份薪资应抛出异常")
    void testCreateDuplicate() {
        // 创建薪资记录
        SalaryDTO dto = createTestSalaryDTO();

        // 先删除该月份可能存在的记录
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, dto.getUserId())
                .eq(OaSalary::getYear, dto.getYear())
                .eq(OaSalary::getMonth, dto.getMonth());
        salaryMapper.delete(wrapper);

        salaryService.create(ADMIN_USER_ID, dto);

        // 再次创建相同月份的薪资应抛出异常
        assertThrows(BusinessException.class, () -> {
            salaryService.create(ADMIN_USER_ID, dto);
        }, "Should throw exception when creating duplicate salary");
    }
}
