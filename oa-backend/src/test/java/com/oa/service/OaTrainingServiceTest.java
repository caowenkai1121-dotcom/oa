package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.TrainingDTO;
import com.oa.exception.BusinessException;
import com.oa.vo.TrainingVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 培训服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaTrainingServiceTest {

    @Autowired
    private OaTrainingService trainingService;

    private static final Long ADMIN_USER_ID = 1L;

    private TrainingDTO createTestTrainingDTO() {
        TrainingDTO dto = new TrainingDTO();
        dto.setTitle("测试培训_" + System.currentTimeMillis());
        dto.setContent("测试培训内容");
        dto.setLecturer("测试讲师");
        dto.setLocation("培训室A");
        dto.setStartTime(LocalDateTime.now().plusDays(1));
        dto.setEndTime(LocalDateTime.now().plusDays(1).plusHours(3));
        dto.setParticipantIds(Arrays.asList(ADMIN_USER_ID));
        return dto;
    }

    @Test
    @DisplayName("测试创建培训")
    void testCreate() {
        TrainingDTO dto = createTestTrainingDTO();

        TrainingVO vo = trainingService.create(ADMIN_USER_ID, dto);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getId(), "ID should be generated");
        assertEquals(dto.getTitle(), vo.getTitle(), "Title should match");
        assertEquals(0, vo.getStatus(), "Initial status should be 0");
    }

    @Test
    @DisplayName("测试更新培训")
    void testUpdate() {
        // 先创建培训
        TrainingVO created = trainingService.create(ADMIN_USER_ID, createTestTrainingDTO());

        // 更新培训
        TrainingDTO updateDto = new TrainingDTO();
        updateDto.setId(created.getId());
        updateDto.setTitle("更新后的培训");
        updateDto.setContent("更新后的内容");
        updateDto.setLecturer("新讲师");
        updateDto.setLocation("培训室B");
        updateDto.setStartTime(LocalDateTime.now().plusDays(2));
        updateDto.setEndTime(LocalDateTime.now().plusDays(2).plusHours(4));

        TrainingVO updated = trainingService.update(ADMIN_USER_ID, updateDto);

        assertEquals("更新后的培训", updated.getTitle(), "Title should be updated");
        assertEquals("新讲师", updated.getLecturer(), "Lecturer should be updated");
    }

    @Test
    @DisplayName("测试删除培训")
    void testDelete() {
        // 先创建培训
        TrainingVO created = trainingService.create(ADMIN_USER_ID, createTestTrainingDTO());

        // 删除培训
        trainingService.delete(ADMIN_USER_ID, created.getId());

        // 验证删除
        TrainingVO deleted = trainingService.getById(created.getId());
        assertNull(deleted, "Training should be deleted");
    }

    @Test
    @DisplayName("测试根据ID获取培训")
    void testGetById() {
        // 先创建培训
        TrainingVO created = trainingService.create(ADMIN_USER_ID, createTestTrainingDTO());

        // 查询培训
        TrainingVO found = trainingService.getById(created.getId());

        assertNotNull(found, "Should be found");
        assertEquals(created.getId(), found.getId(), "ID should match");
    }

    @Test
    @DisplayName("测试分页查询培训列表")
    void testGetPage() {
        Page<TrainingVO> page = trainingService.getPage(1, 10, null);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试获取我参与的培训")
    void testGetMyTraining() {
        Page<TrainingVO> page = trainingService.getMyTraining(ADMIN_USER_ID, 1, 10, null);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试签到")
    void testSign() {
        // 先创建培训
        TrainingVO created = trainingService.create(ADMIN_USER_ID, createTestTrainingDTO());

        // 更新状态为进行中
        trainingService.updateStatus(ADMIN_USER_ID, created.getId(), 1);

        // 签到
        trainingService.sign(ADMIN_USER_ID, created.getId());

        // 验证签到成功（不抛异常即成功）
        assertTrue(true, "Sign should succeed");
    }

    @Test
    @DisplayName("测试更新培训状态")
    void testUpdateStatus() {
        // 先创建培训
        TrainingVO created = trainingService.create(ADMIN_USER_ID, createTestTrainingDTO());
        assertEquals(0, created.getStatus(), "Initial status should be 0");

        // 更新状态为进行中
        TrainingVO updated = trainingService.updateStatus(ADMIN_USER_ID, created.getId(), 1);

        assertEquals(1, updated.getStatus(), "Status should be updated");
    }

    @Test
    @DisplayName("测试更新为结束状态")
    void testUpdateStatusToEnd() {
        // 先创建培训
        TrainingVO created = trainingService.create(ADMIN_USER_ID, createTestTrainingDTO());

        // 先更新为进行中
        trainingService.updateStatus(ADMIN_USER_ID, created.getId(), 1);

        // 再更新为已结束
        TrainingVO updated = trainingService.updateStatus(ADMIN_USER_ID, created.getId(), 2);

        assertEquals(2, updated.getStatus(), "Status should be ended");
    }
}
