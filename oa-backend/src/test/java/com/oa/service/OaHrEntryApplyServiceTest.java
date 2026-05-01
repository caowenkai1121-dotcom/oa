package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.HrEntryApplyDTO;
import com.oa.entity.OaHrEntryApply;
import com.oa.mapper.OaHrEntryApplyMapper;
import com.oa.vo.HrEntryApplyVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 入职申请服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaHrEntryApplyServiceTest {

    @Autowired
    private OaHrEntryApplyService entryApplyService;

    @Autowired
    private OaHrEntryApplyMapper entryApplyMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试提交入职申请")
    void testSubmitApply() {
        HrEntryApplyDTO dto = new HrEntryApplyDTO();
        dto.setApplicantName("测试员工");
        dto.setGender(1);
        dto.setPhone("13800138001");
        dto.setEmail("test@example.com");
        dto.setDeptId(1L);
        dto.setPositionName("软件工程师");
        dto.setEntryDate(LocalDate.now().plusDays(7));
        dto.setProbationMonths(3);
        dto.setSalary(new BigDecimal("15000"));
        dto.setEducation("本科");
        dto.setSchool("测试大学");
        dto.setMajor("计算机科学");
        dto.setWorkYears(3);
        dto.setSubmitNow(false);

        Long id = entryApplyService.submitApply(dto, ADMIN_USER_ID);

        assertNotNull(id, "ID should be generated");

        // 验证记录已创建
        OaHrEntryApply saved = entryApplyMapper.selectById(id);
        assertNotNull(saved, "Entry apply should be saved");
        assertEquals("测试员工", saved.getApplicantName(), "Name should match");
        assertEquals("13800138001", saved.getPhone(), "Phone should match");
        assertEquals(0, saved.getStatus(), "Status should be draft");
    }

    @Test
    @DisplayName("测试更新入职申请")
    void testUpdateApply() {
        // 先创建申请
        HrEntryApplyDTO createDto = new HrEntryApplyDTO();
        createDto.setApplicantName("更新前员工");
        createDto.setGender(1);
        createDto.setPhone("13800138002");
        createDto.setDeptId(1L);
        createDto.setPositionName("测试岗位");
        createDto.setEntryDate(LocalDate.now().plusDays(7));
        createDto.setProbationMonths(3);
        createDto.setSubmitNow(false);

        Long id = entryApplyService.submitApply(createDto, ADMIN_USER_ID);
        assertNotNull(id, "Should be created");

        // 更新申请
        HrEntryApplyDTO updateDto = new HrEntryApplyDTO();
        updateDto.setId(id);
        updateDto.setApplicantName("更新后员工");
        updateDto.setGender(2);
        updateDto.setPhone("13800138003");
        updateDto.setDeptId(1L);
        updateDto.setPositionName("高级测试岗位");
        updateDto.setEntryDate(LocalDate.now().plusDays(10));
        updateDto.setProbationMonths(6);

        entryApplyService.updateApply(updateDto, ADMIN_USER_ID);

        // 验证更新
        OaHrEntryApply updated = entryApplyMapper.selectById(id);
        assertEquals("更新后员工", updated.getApplicantName(), "Name should be updated");
        assertEquals(2, updated.getGender(), "Gender should be updated");
        assertEquals(6, updated.getProbationMonths(), "Probation months should be updated");
    }

    @Test
    @DisplayName("测试删除入职申请")
    void testDeleteApply() {
        // 先创建申请（草稿状态）
        HrEntryApplyDTO dto = new HrEntryApplyDTO();
        dto.setApplicantName("待删除员工");
        dto.setGender(1);
        dto.setPhone("13800138004");
        dto.setDeptId(1L);
        dto.setPositionName("临时岗位");
        dto.setEntryDate(LocalDate.now().plusDays(7));
        dto.setProbationMonths(3);
        dto.setSubmitNow(false);

        Long id = entryApplyService.submitApply(dto, ADMIN_USER_ID);

        // 删除申请
        entryApplyService.deleteApply(id, ADMIN_USER_ID);

        // 验证删除
        OaHrEntryApply deleted = entryApplyMapper.selectById(id);
        assertNull(deleted, "Record should be deleted");
    }

    @Test
    @DisplayName("测试获取入职申请详情")
    void testGetDetail() {
        // 先创建申请
        HrEntryApplyDTO dto = new HrEntryApplyDTO();
        dto.setApplicantName("详情测试员工");
        dto.setGender(1);
        dto.setPhone("13800138005");
        dto.setDeptId(1L);
        dto.setPositionName("详情测试岗位");
        dto.setEntryDate(LocalDate.now().plusDays(7));
        dto.setProbationMonths(3);
        dto.setRemark("这是备注信息");

        Long id = entryApplyService.submitApply(dto, ADMIN_USER_ID);

        // 查询申请
        HrEntryApplyVO found = entryApplyService.getDetail(id);

        assertNotNull(found, "Should be found");
        assertEquals(id, found.getId(), "ID should match");
        assertEquals("详情测试员工", found.getApplicantName(), "Name should match");
        assertEquals("这是备注信息", found.getRemark(), "Remark should match");
    }

    @Test
    @DisplayName("测试分页查询入职申请")
    void testGetPage() {
        Page<HrEntryApplyVO> page = new Page<>(1, 10);
        IPage<HrEntryApplyVO> result = entryApplyService.getPage(page, null, null, null);

        assertNotNull(result, "Page should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(result.getRecords(), "Records should not be null");
    }
}
