package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.entity.*;
import com.oa.mapper.*;
import com.oa.service.OaStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * 统计服务实现
 */
@Service
public class OaStatisticsServiceImpl implements OaStatisticsService {

    @Autowired
    private OaLeaveApplyMapper leaveApplyMapper;

    @Autowired
    private OaOvertimeApplyMapper overtimeApplyMapper;

    @Autowired
    private OaTravelApplyMapper travelApplyMapper;

    @Autowired
    private OaExpenseApplyMapper expenseApplyMapper;

    @Autowired
    private OaAttendanceMapper attendanceMapper;

    @Autowired
    private OaTaskMapper taskMapper;

    @Autowired
    private SysDepartmentMapper departmentMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private OaApprovalTaskMapper approvalTaskMapper;

    @Override
    public Map<String, Object> getApprovalStats() {
        Map<String, Object> result = new HashMap<>();

        // 统计各状态数量
        LambdaQueryWrapper<OaApprovalTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(OaApprovalTask::getTaskStatus, 0, 1, 2);
        List<OaApprovalTask> tasks = approvalTaskMapper.selectList(wrapper);

        long pending = tasks.stream().filter(t -> t.getTaskStatus() == 0).count();
        long approved = tasks.stream().filter(t -> t.getTaskStatus() == 1).count();
        long rejected = tasks.stream().filter(t -> t.getAction() != null && t.getAction() == 2).count();

        result.put("pending", pending);
        result.put("approved", approved);
        result.put("rejected", rejected);
        result.put("total", (long) tasks.size());

        return result;
    }

    @Override
    public List<Map<String, Object>> getApprovalTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());

        // 按周统计
        for (int week = 0; week < 4; week++) {
            LocalDate weekStart = firstDayOfMonth.plusWeeks(week);
            LocalDate weekEnd = weekStart.plusDays(6);
            if (weekEnd.isAfter(today)) {
                weekEnd = today;
            }

            Map<String, Object> weekData = new HashMap<>();
            weekData.put("week", "第" + (week + 1) + "周");

            // 统计各类审批数量
            LambdaQueryWrapper<OaLeaveApply> leaveWrapper = new LambdaQueryWrapper<>();
            leaveWrapper.between(OaLeaveApply::getCreateTime, weekStart.atStartOfDay(), weekEnd.atTime(LocalTime.MAX));
            weekData.put("leave", leaveApplyMapper.selectCount(leaveWrapper));

            LambdaQueryWrapper<OaOvertimeApply> overtimeWrapper = new LambdaQueryWrapper<>();
            overtimeWrapper.between(OaOvertimeApply::getCreateTime, weekStart.atStartOfDay(), weekEnd.atTime(LocalTime.MAX));
            weekData.put("overtime", overtimeApplyMapper.selectCount(overtimeWrapper));

            LambdaQueryWrapper<OaTravelApply> travelWrapper = new LambdaQueryWrapper<>();
            travelWrapper.between(OaTravelApply::getCreateTime, weekStart.atStartOfDay(), weekEnd.atTime(LocalTime.MAX));
            weekData.put("travel", travelApplyMapper.selectCount(travelWrapper));

            LambdaQueryWrapper<OaExpenseApply> expenseWrapper = new LambdaQueryWrapper<>();
            expenseWrapper.between(OaExpenseApply::getCreateTime, weekStart.atStartOfDay(), weekEnd.atTime(LocalTime.MAX));
            weekData.put("expense", expenseApplyMapper.selectCount(expenseWrapper));

            result.add(weekData);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getAttendanceStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        List<SysDepartment> departments = departmentMapper.selectList(
                new LambdaQueryWrapper<SysDepartment>().eq(SysDepartment::getParentId, 0));

        for (SysDepartment dept : departments) {
            Map<String, Object> deptData = new HashMap<>();
            deptData.put("deptName", dept.getDeptName());

            // 统计该部门员工
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(SysUser::getDeptId, dept.getId()).eq(SysUser::getStatus, 1);
            long total = userMapper.selectCount(userWrapper);
            deptData.put("total", total);

            // 统计今日考勤
            LambdaQueryWrapper<OaAttendance> attWrapper = new LambdaQueryWrapper<>();
            attWrapper.apply("user_id IN (SELECT id FROM sys_user WHERE dept_id = {0})", dept.getId())
                    .eq(OaAttendance::getAttendanceDate, today);
            List<OaAttendance> attendances = attendanceMapper.selectList(attWrapper);

            long actual = attendances.size();
            long late = attendances.stream().filter(a -> a.getClockInStatus() != null && a.getClockInStatus() == 2).count();
            long absent = total - actual;

            deptData.put("actual", actual);
            deptData.put("late", late);
            deptData.put("absent", absent);

            result.add(deptData);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getTaskStats() {
        List<Map<String, Object>> result = new ArrayList<>();

        List<SysDepartment> departments = departmentMapper.selectList(
                new LambdaQueryWrapper<SysDepartment>().eq(SysDepartment::getParentId, 0));

        for (SysDepartment dept : departments) {
            Map<String, Object> deptData = new HashMap<>();
            deptData.put("deptName", dept.getDeptName());

            // 统计该部门的任务
            LambdaQueryWrapper<OaTask> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.apply("assignee_id IN (SELECT id FROM sys_user WHERE dept_id = {0})", dept.getId());
            List<OaTask> tasks = taskMapper.selectList(taskWrapper);

            long total = tasks.size();
            long completed = tasks.stream().filter(t -> t.getStatus() != null && t.getStatus() == 2).count();
            long ongoing = tasks.stream().filter(t -> t.getStatus() != null && t.getStatus() == 1).count();
            long overdue = tasks.stream()
                    .filter(t -> t.getStatus() != null && t.getStatus() != 2 && t.getDueDate() != null
                            && t.getDueDate().isBefore(LocalDate.now()))
                    .count();

            deptData.put("total", total);
            deptData.put("completed", completed);
            deptData.put("ongoing", ongoing);
            deptData.put("overdue", overdue);

            result.add(deptData);
        }

        return result;
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> result = new HashMap<>();
        LocalDate today = LocalDate.now();

        // 待办审批数量
        LambdaQueryWrapper<OaApprovalTask> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(OaApprovalTask::getTaskStatus, 0);
        result.put("pendingApprovals", approvalTaskMapper.selectCount(pendingWrapper));

        // 今日考勤人数
        LambdaQueryWrapper<OaAttendance> attWrapper = new LambdaQueryWrapper<>();
        attWrapper.eq(OaAttendance::getAttendanceDate, today);
        result.put("todayAttendance", attendanceMapper.selectCount(attWrapper));

        // 进行中任务数量
        LambdaQueryWrapper<OaTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(OaTask::getStatus, 1);
        result.put("ongoingTasks", taskMapper.selectCount(taskWrapper));

        // 今日会议数量 - 简化处理，返回0
        result.put("todayMeetings", 0);

        return result;
    }
}
