package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.HrTransferApplyDTO;
import com.oa.entity.OaHrTransferApply;
import com.oa.mapper.OaHrTransferApplyMapper;
import com.oa.vo.HrTransferApplyVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 调动申请服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaHrTransferApplyServiceTest {

    @Autowired
    private OaHrTransferApplyService transferApplyService;

    @Autowired
    private OaHrTransferApplyMapper transferApplyMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试提交调动申请-部门调动")
    void testSubmitApply_DeptTransfer() {
        HrTransferApplyDTO dto = new HrTransferApplyDTO();
        dto.setTransferType(1); // 部门调动
        dto.setTargetDeptId(2L);
        dto.setTargetPositionName("高级软件工程师");
        dto.setTargetPositionId(2L);
        dto.setEffectiveDate(LocalDate.now().plusDays(7));
        dto.setTransferReason("部门业务调整，需要调动到新部门");
        dto.setWorkHandover("工作交接：项目A已移交，文档已整理");
        dto.setOriginalSalary(new BigDecimal("15000"));
        dto.setTargetSalary(new BigDecimal("18000"));
        dto.setSubmitNow(false);

        Long id = transferApplyService.submitApply(dto, ADMIN_USER_ID);

        assertNotNull(id, "ID should be generated");

        // 验证记录已创建
        OaHrTransferApply saved = transferApplyMapper.selectById(id);
        assertNotNull(saved, "Transfer apply should be saved");
        assertEquals(1, saved.getTransferType(), "Transfer type should match");
        assertEquals("部门业务调整，需要调动到新部门", saved.getTransferReason(), "Reason should match");
        assertEquals(0, saved.getStatus(), "Status should be draft");
    }

    @Test
    @DisplayName("测试提交调动申请-晋升")
    void testSubmitApply_Promotion() {
        HrTransferApplyDTO dto = new HrTransferApplyDTO();
        dto.setTransferType(4); // 晋升
        dto.setTargetDeptId(1L);
        dto.setTargetPositionId(1L);
        dto.setTargetPositionName("技术经理");
        dto.setEffectiveDate(LocalDate.now().plusDays(7));
        dto.setTransferReason("绩效考核优秀，晋升为技术经理");
        dto.setOriginalSalary(new BigDecimal("18000"));
        dto.setTargetSalary(new BigDecimal("25000"));
        dto.setSubmitNow(false);

        Long id = transferApplyService.submitApply(dto, ADMIN_USER_ID);

        assertNotNull(id, "ID should be generated");

        // 验证记录已创建
        OaHrTransferApply saved = transferApplyMapper.selectById(id);
        assertNotNull(saved, "Transfer apply should be saved");
        assertEquals(4, saved.getTransferType(), "Transfer type should be promotion");
    }

    @Test
    @DisplayName("测试更新调动申请")
    void testUpdateApply() {
        // 先创建申请
        HrTransferApplyDTO createDto = new HrTransferApplyDTO();
        createDto.setTransferType(1);
        createDto.setTargetDeptId(2L);
        createDto.setTargetPositionId(2L);
        createDto.setTargetPositionName("更新前岗位");
        createDto.setEffectiveDate(LocalDate.now().plusDays(7));
        createDto.setTransferReason("更新前原因");
        createDto.setSubmitNow(false);

        Long id = transferApplyService.submitApply(createDto, ADMIN_USER_ID);
        assertNotNull(id, "Should be created");

        // 更新申请
        HrTransferApplyDTO updateDto = new HrTransferApplyDTO();
        updateDto.setId(id);
        updateDto.setTransferType(2);
        updateDto.setTargetDeptId(1L);
        updateDto.setTargetPositionId(1L);
        updateDto.setTargetPositionName("更新后岗位");
        updateDto.setEffectiveDate(LocalDate.now().plusDays(10));
        updateDto.setTransferReason("更新后原因");

        transferApplyService.updateApply(updateDto, ADMIN_USER_ID);

        // 验证更新
        OaHrTransferApply updated = transferApplyMapper.selectById(id);
        assertEquals(2, updated.getTransferType(), "Transfer type should be updated");
        assertEquals("更新后岗位", updated.getTargetPositionName(), "Target position should be updated");
        assertEquals("更新后原因", updated.getTransferReason(), "Reason should be updated");
    }

    @Test
    @DisplayName("测试删除调动申请")
    void testDeleteApply() {
        // 先创建申请（草稿状态）
        HrTransferApplyDTO dto = new HrTransferApplyDTO();
        dto.setTransferType(1);
        dto.setTargetDeptId(2L);
        dto.setTargetPositionId(2L);
        dto.setTargetPositionName("目标岗位");
        dto.setEffectiveDate(LocalDate.now().plusDays(7));
        dto.setTransferReason("待删除申请");
        dto.setSubmitNow(false);

        Long id = transferApplyService.submitApply(dto, ADMIN_USER_ID);

        // 删除申请
        transferApplyService.deleteApply(id, ADMIN_USER_ID);

        // 验证删除
        OaHrTransferApply deleted = transferApplyMapper.selectById(id);
        assertNull(deleted, "Record should be deleted");
    }

    @Test
    @DisplayName("测试获取调动申请详情")
    void testGetDetail() {
        // 先创建申请
        HrTransferApplyDTO dto = new HrTransferApplyDTO();
        dto.setTransferType(3); // 部门+岗位调动
        dto.setTargetDeptId(2L);
        dto.setTargetPositionId(2L);
        dto.setTargetPositionName("目标岗位");
        dto.setEffectiveDate(LocalDate.now().plusDays(7));
        dto.setTransferReason("详情测试调动原因");
        dto.setWorkHandover("详情测试工作交接");

        Long id = transferApplyService.submitApply(dto, ADMIN_USER_ID);

        // 查询申请
        HrTransferApplyVO found = transferApplyService.getDetail(id);

        assertNotNull(found, "Should be found");
        assertEquals(id, found.getId(), "ID should match");
        assertEquals(3, found.getTransferType(), "Transfer type should match");
        assertEquals("详情测试调动原因", found.getTransferReason(), "Reason should match");
    }

    @Test
    @DisplayName("测试分页查询调动申请")
    void testGetPage() {
        Page<HrTransferApplyVO> page = new Page<>(1, 10);
        IPage<HrTransferApplyVO> result = transferApplyService.getPage(page, null, null, null);

        assertNotNull(result, "Page should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(result.getRecords(), "Records should not be null");
    }
}
