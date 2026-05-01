package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.AttendanceQueryDTO;
import com.oa.dto.PageDTO;
import com.oa.dto.SupplementDTO;
import com.oa.entity.OaAttendance;
import com.oa.entity.SysUser;
import com.oa.mapper.OaAttendanceMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaAttendanceService;
import com.oa.vo.AttendanceVO;
import com.oa.vo.SupplementVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考勤服务实现
 */
@Service
public class OaAttendanceServiceImpl implements OaAttendanceService {

    @Autowired
    private OaAttendanceMapper attendanceMapper;

    @Autowired
    private SysUserMapper userMapper;

    /**
     * 上班时间 09:00
     */
    private static final LocalTime WORK_START_TIME = LocalTime.of(9, 0);

    /**
     * 下班时间 18:00
     */
    private static final LocalTime WORK_END_TIME = LocalTime.of(18, 0);

    /**
     * 迟到宽限分钟数
     */
    private static final int LATE_GRACE_MINUTES = 15;

    // 临时存储补卡申请
    private final List<SupplementVO> supplementList = new ArrayList<>();
    private Long supplementIdCounter = 1L;

    @Override
    public AttendanceVO clockIn(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // 检查今天是否已打卡
        OaAttendance existing = attendanceMapper.selectByUserIdAndDate(userId, today);
        if (existing != null && existing.getClockIn() != null) {
            throw new RuntimeException("今日已完成上班打卡");
        }

        // 获取用户信息
        SysUser user = userMapper.selectById(userId);

        // 判断是否迟到
        LocalTime currentTime = now.toLocalTime();
        int clockInStatus = 1; // 正常
        if (currentTime.isAfter(WORK_START_TIME.plusMinutes(LATE_GRACE_MINUTES))) {
            clockInStatus = 2; // 迟到
        }

        // 创建或更新考勤记录
        OaAttendance attendance;
        if (existing != null) {
            attendance = existing;
        } else {
            attendance = new OaAttendance();
            attendance.setUserId(userId);
            attendance.setUserName(user.getRealName());
            attendance.setDeptId(user.getDeptId());
            attendance.setAttendanceDate(today);
            attendance.setClockOutStatus(3); // 默认旷工，下班打卡后更新
        }

        attendance.setClockIn(now);
        attendance.setClockInStatus(clockInStatus);

        if (existing != null) {
            attendanceMapper.updateById(attendance);
        } else {
            attendanceMapper.insert(attendance);
        }

        return convertToVO(attendance);
    }

    @Override
    public AttendanceVO clockOut(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // 获取今天的考勤记录
        OaAttendance attendance = attendanceMapper.selectByUserIdAndDate(userId, today);
        if (attendance == null || attendance.getClockIn() == null) {
            throw new RuntimeException("请先完成上班打卡");
        }

        if (attendance.getClockOut() != null) {
            throw new RuntimeException("今日已完成下班打卡");
        }

        // 判断是否早退
        LocalTime currentTime = now.toLocalTime();
        int clockOutStatus = 1; // 正常
        if (currentTime.isBefore(WORK_END_TIME)) {
            clockOutStatus = 2; // 早退
        }

        attendance.setClockOut(now);
        attendance.setClockOutStatus(clockOutStatus);

        // 计算工作时长
        long minutes = ChronoUnit.MINUTES.between(attendance.getClockIn(), now);
        BigDecimal workHours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
        attendance.setWorkHours(workHours);

        // 计算加班时长（超过9小时算加班）
        BigDecimal standardHours = BigDecimal.valueOf(9);
        if (workHours.compareTo(standardHours) > 0) {
            attendance.setOvertimeHours(workHours.subtract(standardHours));
        }

        attendanceMapper.updateById(attendance);

        return convertToVO(attendance);
    }

    @Override
    public AttendanceVO getTodayStatus(Long userId) {
        LocalDate today = LocalDate.now();
        OaAttendance attendance = attendanceMapper.selectByUserIdAndDate(userId, today);

        if (attendance == null) {
            AttendanceVO vo = new AttendanceVO();
            vo.setUserId(userId);
            vo.setAttendanceDate(today);
            vo.setHasClockIn(false);
            vo.setHasClockOut(false);
            return vo;
        }

        AttendanceVO vo = convertToVO(attendance);
        vo.setHasClockIn(attendance.getClockIn() != null);
        vo.setHasClockOut(attendance.getClockOut() != null);
        return vo;
    }

    @Override
    public Page<AttendanceVO> getAttendanceList(AttendanceQueryDTO dto, Long userId) {
        Page<OaAttendance> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<OaAttendance> wrapper = new LambdaQueryWrapper<>();

        // 如果不是管理员，只能查看自己的考勤
        SysUser user = userMapper.selectById(userId);
        if (user.getUserType() != 3) {
            wrapper.eq(OaAttendance::getUserId, userId);
        } else {
            // 管理员可以按用户或部门筛选
            if (dto.getUserId() != null) {
                wrapper.eq(OaAttendance::getUserId, dto.getUserId());
            }
            if (dto.getDeptId() != null) {
                wrapper.eq(OaAttendance::getDeptId, dto.getDeptId());
            }
        }

        // 日期筛选
        if (dto.getYear() != null && dto.getMonth() != null) {
            wrapper.apply("YEAR(attendance_date) = {0} AND MONTH(attendance_date) = {1}",
                    dto.getYear(), dto.getMonth());
        } else if (dto.getStartDate() != null && dto.getEndDate() != null) {
            wrapper.between(OaAttendance::getAttendanceDate, dto.getStartDate(), dto.getEndDate());
        }

        wrapper.orderByDesc(OaAttendance::getAttendanceDate);

        Page<OaAttendance> result = attendanceMapper.selectPage(page, wrapper);

        Page<AttendanceVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).toList());

        return voPage;
    }

    @Override
    public AttendanceVO getStatistics(Long userId, Integer year, Integer month) {
        List<OaAttendance> list = attendanceMapper.selectByUserIdAndMonth(userId, year, month);

        AttendanceVO vo = new AttendanceVO();

        int normalDays = 0, lateDays = 0, earlyDays = 0, absentDays = 0;

        for (OaAttendance a : list) {
            if (a.getClockInStatus() != null && a.getClockInStatus() == 2) lateDays++;
            if (a.getClockOutStatus() != null && a.getClockOutStatus() == 2) earlyDays++;
            if ((a.getClockInStatus() != null && a.getClockInStatus() == 3) ||
                (a.getClockOutStatus() != null && a.getClockOutStatus() == 3)) absentDays++;
            if (a.getClockInStatus() != null && a.getClockInStatus() == 1 &&
                a.getClockOutStatus() != null && a.getClockOutStatus() == 1) normalDays++;
        }

        vo.setNormalDays(normalDays);
        vo.setLateDays(lateDays);
        vo.setEarlyDays(earlyDays);
        vo.setAbsentDays(absentDays);

        return vo;
    }

    @Override
    public Map<String, Object> getSupplementStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        // 统计当前用户的补卡数据
        long total = supplementList.stream().filter(s -> s.getUserId().equals(userId)).count();
        long approved = supplementList.stream().filter(s -> s.getUserId().equals(userId) && s.getStatus() == 1).count();
        long rejected = supplementList.stream().filter(s -> s.getUserId().equals(userId) && s.getStatus() == 2).count();
        long pending = supplementList.stream().filter(s -> s.getUserId().equals(userId) && s.getStatus() == 0).count();

        stats.put("total", (int) total);
        stats.put("approved", (int) approved);
        stats.put("rejected", (int) rejected);
        stats.put("pending", (int) pending);
        return stats;
    }

    @Override
    public Page<SupplementVO> getSupplementList(Long userId, PageDTO dto, String startDate, String endDate, Integer status) {
        List<SupplementVO> filtered = new ArrayList<>(supplementList.stream()
                .filter(s -> s.getUserId().equals(userId))
                .toList());

        if (status != null) {
            filtered = filtered.stream().filter(s -> status.equals(s.getStatus())).toList();
        }

        int total = filtered.size();
        int start = (dto.getPageNum() - 1) * dto.getPageSize();
        int end = Math.min(start + dto.getPageSize(), total);

        Page<SupplementVO> page = new Page<>(dto.getPageNum(), dto.getPageSize(), total);
        if (start < total) {
            page.setRecords(filtered.subList(start, end));
        }
        return page;
    }

    @Override
    public void applySupplement(Long userId, SupplementDTO dto) {
        SupplementVO vo = new SupplementVO();
        vo.setId(supplementIdCounter++);
        vo.setUserId(userId);
        vo.setAttendanceDate(dto.getAttendanceDate());
        vo.setType(dto.getType());
        vo.setTypeText(dto.getType() == 1 ? "上班补卡" : "下班补卡");
        vo.setSupplementTime(dto.getSupplementTime());
        vo.setReason(dto.getReason());
        vo.setStatus(0);
        vo.setStatusText("待审批");
        vo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        supplementList.add(vo);
    }

    @Override
    public void cancelSupplement(Long userId, Long id) {
        supplementList.removeIf(s -> s.getId().equals(id) && s.getUserId().equals(userId) && s.getStatus() == 0);
    }

    @Override
    public SupplementVO getSupplementDetail(Long id) {
        return supplementList.stream().filter(s -> s.getId().equals(id)).findFirst().orElse(null);
    }

    private AttendanceVO convertToVO(OaAttendance attendance) {
        AttendanceVO vo = new AttendanceVO();
        vo.setId(attendance.getId());
        vo.setUserId(attendance.getUserId());
        vo.setUserName(attendance.getUserName());
        vo.setDeptId(attendance.getDeptId());
        vo.setAttendanceDate(attendance.getAttendanceDate());
        vo.setClockIn(attendance.getClockIn());
        vo.setClockOut(attendance.getClockOut());
        vo.setClockInStatus(attendance.getClockInStatus());
        vo.setClockOutStatus(attendance.getClockOutStatus());
        vo.setWorkHours(attendance.getWorkHours());
        vo.setOvertimeHours(attendance.getOvertimeHours());
        vo.setRemark(attendance.getRemark());
        vo.setCreateTime(attendance.getCreateTime());

        // 设置状态文本
        vo.setClockInStatusText(getClockInStatusText(attendance.getClockInStatus()));
        vo.setClockOutStatusText(getClockOutStatusText(attendance.getClockOutStatus()));

        return vo;
    }

    private String getClockInStatusText(Integer status) {
        if (status == null) return "-";
        switch (status) {
            case 1: return "正常";
            case 2: return "迟到";
            case 3: return "旷工";
            default: return "-";
        }
    }

    private String getClockOutStatusText(Integer status) {
        if (status == null) return "-";
        switch (status) {
            case 1: return "正常";
            case 2: return "早退";
            case 3: return "旷工";
            default: return "-";
        }
    }
}
