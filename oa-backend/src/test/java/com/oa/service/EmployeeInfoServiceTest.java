package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.OaApplication;
import com.oa.entity.OaEmployeeContract;
import com.oa.entity.OaEmployeeEducation;
import com.oa.entity.OaEmployeeWorkHistory;
import com.oa.entity.OaEmployeeFamily;
import com.oa.entity.OaEmployeeCertificate;
import com.oa.mapper.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 员工档案服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class EmployeeInfoServiceTest {

    @Autowired
    private OaEmployeeContractMapper contractMapper;

    @Autowired
    private OaEmployeeEducationMapper educationMapper;

    @Autowired
    private OaEmployeeWorkHistoryMapper workHistoryMapper;

    @Autowired
    private OaEmployeeFamilyMapper familyMapper;

    @Autowired
    private OaEmployeeCertificateMapper certificateMapper;

    private static final Long TEST_USER_ID = 1L;

    @Test
    @DisplayName("测试创建员工合同")
    void testCreateEmployeeContract() {
        OaEmployeeContract contract = new OaEmployeeContract();
        contract.setUserId(TEST_USER_ID);
        contract.setContractNo("CONTRACT-2024-001");
        contract.setContractType(1); // 固定期限
        contract.setStartDate(LocalDate.now());
        contract.setEndDate(LocalDate.now().plusYears(3));
        contract.setSignDate(LocalDate.now());
        contract.setProbationMonths(3);
        contract.setContractStatus(1); // 生效中

        int result = contractMapper.insert(contract);
        assertEquals(1, result, "Insert should return 1");
        assertNotNull(contract.getId(), "ID should be generated");

        // 查询验证
        OaEmployeeContract saved = contractMapper.selectById(contract.getId());
        assertNotNull(saved, "Contract should be saved");
        assertEquals("CONTRACT-2024-001", saved.getContractNo(), "Contract no should match");
        assertEquals(1, saved.getContractStatus(), "Contract status should be active");
    }

    @Test
    @DisplayName("测试创建教育经历")
    void testCreateEducation() {
        OaEmployeeEducation education = new OaEmployeeEducation();
        education.setUserId(TEST_USER_ID);
        education.setSchool("测试大学");
        education.setMajor("计算机科学");
        education.setEducation("本科");
        education.setDegree("工学学士");
        education.setStartDate(LocalDate.of(2015, 9, 1));
        education.setEndDate(LocalDate.of(2019, 6, 30));
        education.setIsHighest(1);

        int result = educationMapper.insert(education);
        assertEquals(1, result, "Insert should return 1");

        // 查询验证
        LambdaQueryWrapper<OaEmployeeEducation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeEducation::getUserId, TEST_USER_ID);
        wrapper.eq(OaEmployeeEducation::getSchool, "测试大学");
        OaEmployeeEducation saved = educationMapper.selectOne(wrapper);
        assertNotNull(saved, "Education should be saved");
        assertEquals("计算机科学", saved.getMajor(), "Major should match");
    }

    @Test
    @DisplayName("测试创建工作经历")
    void testCreateWorkHistory() {
        OaEmployeeWorkHistory workHistory = new OaEmployeeWorkHistory();
        workHistory.setUserId(TEST_USER_ID);
        workHistory.setCompany("测试公司");
        workHistory.setDepartment("技术部");
        workHistory.setPosition("软件工程师");
        workHistory.setStartDate(LocalDate.of(2019, 7, 1));
        workHistory.setEndDate(LocalDate.of(2023, 12, 31));
        workHistory.setWorkContent("负责后端开发工作");
        workHistory.setLeaveReason("个人发展");

        int result = workHistoryMapper.insert(workHistory);
        assertEquals(1, result, "Insert should return 1");

        // 查询验证
        LambdaQueryWrapper<OaEmployeeWorkHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeWorkHistory::getUserId, TEST_USER_ID);
        wrapper.eq(OaEmployeeWorkHistory::getCompany, "测试公司");
        OaEmployeeWorkHistory saved = workHistoryMapper.selectOne(wrapper);
        assertNotNull(saved, "Work history should be saved");
        assertEquals("技术部", saved.getDepartment(), "Department should match");
    }

    @Test
    @DisplayName("测试创建家庭成员")
    void testCreateFamily() {
        OaEmployeeFamily family = new OaEmployeeFamily();
        family.setUserId(TEST_USER_ID);
        family.setName("测试家属");
        family.setRelationship("配偶");
        family.setGender(2); // 女
        family.setPhone("13800138000");
        family.setWorkUnit("测试单位");
        family.setPosition("职员");
        family.setIsEmergency(1);

        int result = familyMapper.insert(family);
        assertEquals(1, result, "Insert should return 1");

        // 查询验证
        LambdaQueryWrapper<OaEmployeeFamily> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeFamily::getUserId, TEST_USER_ID);
        wrapper.eq(OaEmployeeFamily::getName, "测试家属");
        OaEmployeeFamily saved = familyMapper.selectOne(wrapper);
        assertNotNull(saved, "Family should be saved");
        assertEquals("配偶", saved.getRelationship(), "Relationship should match");
        assertEquals(1, saved.getIsEmergency(), "IsEmergency should be 1");
    }

    @Test
    @DisplayName("测试创建证件")
    void testCreateCertificate() {
        OaEmployeeCertificate certificate = new OaEmployeeCertificate();
        certificate.setUserId(TEST_USER_ID);
        certificate.setCertificateType("身份证");
        certificate.setCertificateName("居民身份证");
        certificate.setCertificateNo("110101199001011234");
        certificate.setIssueDate(LocalDate.of(2010, 1, 1));
        certificate.setExpireDate(LocalDate.of(2030, 1, 1));
        certificate.setIssueOrg("公安局");
        certificate.setStatus(1); // 有效

        int result = certificateMapper.insert(certificate);
        assertEquals(1, result, "Insert should return 1");

        // 查询验证
        LambdaQueryWrapper<OaEmployeeCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeCertificate::getUserId, TEST_USER_ID);
        wrapper.eq(OaEmployeeCertificate::getCertificateType, "身份证");
        OaEmployeeCertificate saved = certificateMapper.selectOne(wrapper);
        assertNotNull(saved, "Certificate should be saved");
        assertEquals("居民身份证", saved.getCertificateName(), "Certificate name should match");
        assertEquals(1, saved.getStatus(), "Status should be valid");
    }

    @Test
    @DisplayName("测试更新员工合同状态")
    void testUpdateContractStatus() {
        // 先创建合同
        OaEmployeeContract contract = new OaEmployeeContract();
        contract.setUserId(TEST_USER_ID);
        contract.setContractType(1);
        contract.setStartDate(LocalDate.now());
        contract.setContractStatus(1);
        contractMapper.insert(contract);

        // 更新状态
        contract.setContractStatus(3); // 已解除
        contract.setTerminateDate(LocalDate.now());
        contract.setTerminateReason("测试解除");
        int result = contractMapper.updateById(contract);
        assertEquals(1, result, "Update should return 1");

        // 验证更新
        OaEmployeeContract updated = contractMapper.selectById(contract.getId());
        assertEquals(3, updated.getContractStatus(), "Status should be terminated");
        assertEquals("测试解除", updated.getTerminateReason(), "Reason should match");
    }

    @Test
    @DisplayName("测试删除教育经历")
    void testDeleteEducation() {
        // 先创建
        OaEmployeeEducation education = new OaEmployeeEducation();
        education.setUserId(TEST_USER_ID);
        education.setSchool("待删除学校");
        education.setEducation("本科");
        educationMapper.insert(education);

        Long id = education.getId();
        assertNotNull(id, "ID should be generated");

        // 删除
        int result = educationMapper.deleteById(id);
        assertEquals(1, result, "Delete should return 1");

        // 验证删除
        OaEmployeeEducation deleted = educationMapper.selectById(id);
        assertNull(deleted, "Record should be deleted");
    }
}
