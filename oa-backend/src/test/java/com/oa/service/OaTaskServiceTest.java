package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.TaskDTO;
import com.oa.entity.OaTask;
import com.oa.mapper.OaTaskMapper;
import com.oa.vo.TaskVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 任务服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaTaskServiceTest {

    @Autowired
    private OaTaskService taskService;

    @Autowired
    private OaTaskMapper taskMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试创建任务")
    void testCreate() {
        TaskDTO dto = new TaskDTO();
        dto.setTitle("测试任务_" + System.currentTimeMillis());
        dto.setContent("这是一个测试任务的内容");
        dto.setAssigneeId(ADMIN_USER_ID);
        dto.setPriority(2);
        dto.setStartDate(LocalDate.now());
        dto.setDueDate(LocalDate.now().plusDays(7));

        TaskVO vo = taskService.create(ADMIN_USER_ID, dto);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getId(), "ID should be generated");
        assertEquals(dto.getTitle(), vo.getTitle(), "Title should match");
        assertEquals(0, vo.getStatus(), "Initial status should be 0");
    }

    @Test
    @DisplayName("测试更新任务")
    void testUpdate() {
        // 先创建任务
        TaskDTO createDto = new TaskDTO();
        createDto.setTitle("更新前任务_" + System.currentTimeMillis());
        createDto.setAssigneeId(ADMIN_USER_ID);
        createDto.setPriority(1);

        TaskVO created = taskService.create(ADMIN_USER_ID, createDto);

        // 更新任务
        TaskDTO updateDto = new TaskDTO();
        updateDto.setId(created.getId());
        updateDto.setTitle("更新后任务");
        updateDto.setContent("更新后的内容");
        updateDto.setAssigneeId(ADMIN_USER_ID);
        updateDto.setPriority(3);

        TaskVO updated = taskService.update(ADMIN_USER_ID, updateDto);

        assertEquals("更新后任务", updated.getTitle(), "Title should be updated");
        assertEquals(3, updated.getPriority(), "Priority should be updated");
    }

    @Test
    @DisplayName("测试删除任务")
    void testDelete() {
        // 先创建任务
        TaskDTO dto = new TaskDTO();
        dto.setTitle("待删除任务_" + System.currentTimeMillis());
        dto.setAssigneeId(ADMIN_USER_ID);

        TaskVO created = taskService.create(ADMIN_USER_ID, dto);

        // 删除任务
        taskService.delete(ADMIN_USER_ID, created.getId());

        // 验证删除（逻辑删除）
        OaTask deleted = taskMapper.selectById(created.getId());
        assertNull(deleted, "Task should be deleted");
    }

    @Test
    @DisplayName("测试根据ID获取任务")
    void testGetById() {
        // 先创建任务
        TaskDTO dto = new TaskDTO();
        dto.setTitle("查询测试任务_" + System.currentTimeMillis());
        dto.setAssigneeId(ADMIN_USER_ID);

        TaskVO created = taskService.create(ADMIN_USER_ID, dto);

        // 查询任务
        TaskVO found = taskService.getById(created.getId());

        assertNotNull(found, "Should be found");
        assertEquals(created.getId(), found.getId(), "ID should match");
    }

    @Test
    @DisplayName("测试获取我创建的任务")
    void testGetMyCreated() {
        Page<TaskVO> page = taskService.getMyCreated(ADMIN_USER_ID, 1, 10, null);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试获取我负责的任务")
    void testGetMyAssigned() {
        Page<TaskVO> page = taskService.getMyAssigned(ADMIN_USER_ID, 1, 10, null);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试更新任务状态")
    void testUpdateStatus() {
        // 先创建任务
        TaskDTO dto = new TaskDTO();
        dto.setTitle("状态测试任务_" + System.currentTimeMillis());
        dto.setAssigneeId(ADMIN_USER_ID);

        TaskVO created = taskService.create(ADMIN_USER_ID, dto);

        // 更新状态为已完成
        TaskVO updated = taskService.updateStatus(ADMIN_USER_ID, created.getId(), 2);

        assertEquals(2, updated.getStatus(), "Status should be updated to completed");
    }

    @Test
    @DisplayName("测试更新任务进度")
    void testUpdateProgress() {
        // 先创建任务
        TaskDTO dto = new TaskDTO();
        dto.setTitle("进度测试任务_" + System.currentTimeMillis());
        dto.setAssigneeId(ADMIN_USER_ID);

        TaskVO created = taskService.create(ADMIN_USER_ID, dto);

        // 更新进度
        TaskVO updated = taskService.updateProgress(ADMIN_USER_ID, created.getId(), 50);

        assertEquals(50, updated.getProgress(), "Progress should be updated");
    }
}
