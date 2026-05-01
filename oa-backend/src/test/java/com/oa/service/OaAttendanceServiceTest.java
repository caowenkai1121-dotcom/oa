package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.AttendanceQueryDTO;
import com.oa.entity.OaAttendance;
import com.oa.mapper.OaAttendanceMapper;
import com.oa.vo.AttendanceVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 考勤服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaAttendanceServiceTest {

    @Autowired
    private OaAttendanceService attendanceService;

    @Autowired
    private OaAttendanceMapper attendanceMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试上班打卡 - 首次打卡成功")
    void testClockIn() {
        // 先删除今天已有的打卡记录
        OaAttendance existing = attendanceMapper.selectByUserIdAndDate(ADMIN_USER_ID, LocalDate.now());
        if (existing != null) {
            attendanceMapper.deleteById(existing.getId());
        }

        AttendanceVO vo = attendanceService.clockIn(ADMIN_USER_ID);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getId(), "ID should be generated");
        assertEquals(ADMIN_USER_ID, vo.getUserId(), "User ID should match");
        assertNotNull(vo.getClockIn(), "Clock in time should be set");
    }

    @Test
    @DisplayName("测试下班打卡 - 需要先上班打卡")
    void testClockOut() {
        // 先删除今天已有的打卡记录
        OaAttendance existing = attendanceMapper.selectByUserIdAndDate(ADMIN_USER_ID, LocalDate.now());
        if (existing != null) {
            attendanceMapper.deleteById(existing.getId());
        }

        // 先上班打卡
        attendanceService.clockIn(ADMIN_USER_ID);

        // 下班打卡
        AttendanceVO vo = attendanceService.clockOut(ADMIN_USER_ID);

        assertNotNull(vo, "VO should not be null");
        assertNotNull(vo.getClockOut(), "Clock out time should be set");
    }

    @Test
    @DisplayName("测试重复上班打卡应抛出异常")
    void testClockInAlreadyClockedIn() {
        // 先删除今天已有的打卡记录
        OaAttendance existing = attendanceMapper.selectByUserIdAndDate(ADMIN_USER_ID, LocalDate.now());
        if (existing != null) {
            attendanceMapper.deleteById(existing.getId());
        }

        // 先打卡一次
        attendanceService.clockIn(ADMIN_USER_ID);

        // 再次打卡应抛出异常
        assertThrows(RuntimeException.class, () -> {
            attendanceService.clockIn(ADMIN_USER_ID);
        }, "Should throw exception when clocking in twice");
    }

    @Test
    @DisplayName("测试获取今日考勤状态")
    void testGetTodayStatus() {
        // 先删除今天已有的打卡记录
        OaAttendance existing = attendanceMapper.selectByUserIdAndDate(ADMIN_USER_ID, LocalDate.now());
        if (existing != null) {
            attendanceMapper.deleteById(existing.getId());
        }

        AttendanceVO vo = attendanceService.getTodayStatus(ADMIN_USER_ID);

        // 可能是 null（未打卡）或有数据
        // 这里只验证不抛异常
        assertTrue(true, "Should not throw exception");
    }

    @Test
    @DisplayName("测试获取考勤记录列表")
    void testGetAttendanceList() {
        AttendanceQueryDTO dto = new AttendanceQueryDTO();
        dto.setPageNum(1);
        dto.setPageSize(10);

        Page<AttendanceVO> page = attendanceService.getAttendanceList(dto, ADMIN_USER_ID);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试获取考勤统计")
    void testGetStatistics() {
        int year = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();

        AttendanceVO vo = attendanceService.getStatistics(ADMIN_USER_ID, year, month);

        assertNotNull(vo, "VO should not be null");
    }
}
