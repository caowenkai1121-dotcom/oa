package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.LeaveApplyDTO;
import com.oa.entity.OaLeaveApply;
import com.oa.mapper.OaLeaveApplyMapper;
import com.oa.vo.LeaveApplyVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 请假申请服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaLeaveApplyServiceTest {

    @Autowired
    private OaLeaveApplyService leaveApplyService;

    @Autowired
    private OaLeaveApplyMapper leaveApplyMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试提交请假申请")
    void testSubmitApply() {
        LeaveApplyDTO dto = new LeaveApplyDTO();
        dto.setLeaveType(1); // 事假
        dto.setStartDate(LocalDateTime.now().plusDays(1));
        dto.setEndDate(LocalDateTime.now().plusDays(2));
        dto.setDuration(new BigDecimal("1.0"));
        dto.setReason("测试请假申请");
        dto.setSubmitNow(true);

        Long id = leaveApplyService.submitApply(dto, ADMIN_USER_ID);

        assertNotNull(id, "ID should be generated");

        // 验证记录已创建
        OaLeaveApply saved = leaveApplyMapper.selectById(id);
        assertNotNull(saved, "Leave apply should be saved");
        assertEquals(1, saved.getLeaveType(), "Leave type should match");
        assertEquals("测试请假申请", saved.getReason(), "Reason should match");
    }

    @Test
    @DisplayName("测试更新请假申请")
    void testUpdateApply() {
        // 先创建申请
        LeaveApplyDTO createDto = new LeaveApplyDTO();
        createDto.setLeaveType(1);
        createDto.setStartDate(LocalDateTime.now().plusDays(1));
        createDto.setEndDate(LocalDateTime.now().plusDays(2));
        createDto.setDuration(new BigDecimal("1.0"));
        createDto.setReason("更新前原因");
        createDto.setSubmitNow(false); // 保存为草稿

        Long id = leaveApplyService.submitApply(createDto, ADMIN_USER_ID);
        assertNotNull(id, "Should be created");

        // 更新申请
        LeaveApplyDTO updateDto = new LeaveApplyDTO();
        updateDto.setId(id);
        updateDto.setLeaveType(2); // 病假
        updateDto.setStartDate(LocalDateTime.now().plusDays(1));
        updateDto.setEndDate(LocalDateTime.now().plusDays(3));
        updateDto.setDuration(new BigDecimal("2.0"));
        updateDto.setReason("更新后原因");

        leaveApplyService.updateApply(updateDto, ADMIN_USER_ID);

        // 验证更新
        OaLeaveApply updated = leaveApplyMapper.selectById(id);
        assertEquals(2, updated.getLeaveType(), "Leave type should be updated");
        assertEquals(new BigDecimal("2.0"), updated.getDuration(), "Duration should be updated");
        assertEquals("更新后原因", updated.getReason(), "Reason should be updated");
    }

    @Test
    @DisplayName("测试删除请假申请")
    void testDeleteApply() {
        // 先创建申请（草稿状态）
        LeaveApplyDTO dto = new LeaveApplyDTO();
        dto.setLeaveType(1);
        dto.setStartDate(LocalDateTime.now().plusDays(1));
        dto.setEndDate(LocalDateTime.now().plusDays(2));
        dto.setDuration(new BigDecimal("1.0"));
        dto.setReason("待删除申请");
        dto.setSubmitNow(false); // 保存为草稿以便可以删除

        Long id = leaveApplyService.submitApply(dto, ADMIN_USER_ID);

        // 删除申请
        leaveApplyService.deleteApply(id, ADMIN_USER_ID);

        // 验证删除
        OaLeaveApply deleted = leaveApplyMapper.selectById(id);
        assertNull(deleted, "Record should be deleted");
    }

    @Test
    @DisplayName("测试获取请假申请详情")
    void testGetDetail() {
        // 先创建申请
        LeaveApplyDTO dto = new LeaveApplyDTO();
        dto.setLeaveType(1);
        dto.setStartDate(LocalDateTime.now().plusDays(1));
        dto.setEndDate(LocalDateTime.now().plusDays(2));
        dto.setDuration(new BigDecimal("1.0"));
        dto.setReason("查询测试");

        Long id = leaveApplyService.submitApply(dto, ADMIN_USER_ID);

        // 查询申请
        LeaveApplyVO found = leaveApplyService.getDetail(id);

        assertNotNull(found, "Should be found");
        assertEquals(id, found.getId(), "ID should match");
        assertEquals("查询测试", found.getReason(), "Reason should match");
    }

    @Test
    @DisplayName("测试分页查询用户请假申请")
    void testGetUserPage() {
        Page<LeaveApplyVO> page = new Page<>(1, 10);
        IPage<LeaveApplyVO> result = leaveApplyService.getUserPage(page, ADMIN_USER_ID);

        assertNotNull(result, "Page should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(result.getRecords(), "Records should not be null");
    }
}
