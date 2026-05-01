package com.oa.service;

import com.oa.OaApplication;
import com.oa.dto.ScheduleDTO;
import com.oa.entity.OaSchedule;
import com.oa.mapper.OaScheduleMapper;
import com.oa.vo.ScheduleVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 日程服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaScheduleServiceTest {

    @Autowired
    private OaScheduleService scheduleService;

    @Autowired
    private OaScheduleMapper scheduleMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试创建日程")
    void testCreate() {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setTitle("测试日程_" + System.currentTimeMillis());
        dto.setContent("测试日程内容");
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(2));
        dto.setLocation("会议室G");
        dto.setAllDay(0);
        dto.setReminder(1);

        ScheduleVO vo = scheduleService.create(ADMIN_USER_ID, dto);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getId(), "ID should be generated");
        assertEquals(dto.getTitle(), vo.getTitle(), "Title should match");
    }

    @Test
    @DisplayName("测试更新日程")
    void testUpdate() {
        // 先创建日程
        ScheduleDTO createDto = new ScheduleDTO();
        createDto.setTitle("更新前日程_" + System.currentTimeMillis());
        createDto.setStartTime(LocalDateTime.now().plusHours(1));
        createDto.setEndTime(LocalDateTime.now().plusHours(2));

        ScheduleVO created = scheduleService.create(ADMIN_USER_ID, createDto);

        // 更新日程
        ScheduleDTO updateDto = new ScheduleDTO();
        updateDto.setId(created.getId());
        updateDto.setTitle("更新后日程");
        updateDto.setContent("更新后的内容");
        updateDto.setStartTime(LocalDateTime.now().plusHours(3));
        updateDto.setEndTime(LocalDateTime.now().plusHours(4));

        ScheduleVO updated = scheduleService.update(ADMIN_USER_ID, updateDto);

        assertEquals("更新后日程", updated.getTitle(), "Title should be updated");
        assertEquals("更新后的内容", updated.getContent(), "Content should be updated");
    }

    @Test
    @DisplayName("测试删除日程")
    void testDelete() {
        // 先创建日程
        ScheduleDTO dto = new ScheduleDTO();
        dto.setTitle("待删除日程_" + System.currentTimeMillis());
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(2));

        ScheduleVO created = scheduleService.create(ADMIN_USER_ID, dto);

        // 删除日程
        scheduleService.delete(ADMIN_USER_ID, created.getId());

        // 验证删除
        OaSchedule deleted = scheduleMapper.selectById(created.getId());
        assertNull(deleted, "Schedule should be deleted");
    }

    @Test
    @DisplayName("测试根据ID获取日程")
    void testGetById() {
        // 先创建日程
        ScheduleDTO dto = new ScheduleDTO();
        dto.setTitle("查询测试日程_" + System.currentTimeMillis());
        dto.setStartTime(LocalDateTime.now().plusHours(1));
        dto.setEndTime(LocalDateTime.now().plusHours(2));

        ScheduleVO created = scheduleService.create(ADMIN_USER_ID, dto);

        // 查询日程
        ScheduleVO found = scheduleService.getById(ADMIN_USER_ID, created.getId());

        assertNotNull(found, "Should be found");
        assertEquals(created.getId(), found.getId(), "ID should match");
    }

    @Test
    @DisplayName("测试获取今日日程")
    void testGetToday() {
        List<ScheduleVO> list = scheduleService.getToday(ADMIN_USER_ID);

        assertNotNull(list, "List should not be null");
    }

    @Test
    @DisplayName("测试获取指定日期的日程")
    void testGetByDate() {
        String date = LocalDateTime.now().toLocalDate().toString();

        List<ScheduleVO> list = scheduleService.getByDate(ADMIN_USER_ID, date);

        assertNotNull(list, "List should not be null");
    }

    @Test
    @DisplayName("测试获取指定时间范围的日程")
    void testGetByTimeRange() {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now().plusDays(7);

        List<ScheduleVO> list = scheduleService.getByTimeRange(ADMIN_USER_ID, start, end);

        assertNotNull(list, "List should not be null");
    }
}
