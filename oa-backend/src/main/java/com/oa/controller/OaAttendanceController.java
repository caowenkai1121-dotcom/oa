package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.AttendanceQueryDTO;
import com.oa.dto.PageDTO;
import com.oa.dto.SupplementDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaAttendanceService;
import com.oa.utils.RequestUtils;
import com.oa.vo.AttendanceVO;
import com.oa.vo.SupplementVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 考勤控制器
 */
@RestController
@RequestMapping("/attendance")
public class OaAttendanceController {

    @Autowired
    private OaAttendanceService attendanceService;

    /**
     * 上班打卡
     */
    @PostMapping("/clock-in")
    public Result<AttendanceVO> clockIn() {
        LoginUser user = RequestUtils.getLoginUser();
        AttendanceVO vo = attendanceService.clockIn(user.getUserId());
        return Result.success("打卡成功", vo);
    }

    /**
     * 下班打卡
     */
    @PostMapping("/clock-out")
    public Result<AttendanceVO> clockOut() {
        LoginUser user = RequestUtils.getLoginUser();
        AttendanceVO vo = attendanceService.clockOut(user.getUserId());
        return Result.success("打卡成功", vo);
    }

    /**
     * 获取今日考勤状态
     */
    @GetMapping("/today")
    public Result<AttendanceVO> getTodayStatus() {
        LoginUser user = RequestUtils.getLoginUser();
        AttendanceVO vo = attendanceService.getTodayStatus(user.getUserId());
        return Result.success(vo);
    }

    /**
     * 获取考勤记录列表
     */
    @GetMapping("/list")
    public Result<List<AttendanceVO>> getList(AttendanceQueryDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<AttendanceVO> page = attendanceService.getAttendanceList(dto, user.getUserId());
        return Result.success(page.getRecords(), page.getTotal());
    }

    /**
     * 获取考勤统计
     */
    @GetMapping("/statistics")
    public Result<AttendanceVO> getStatistics(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        // 默认当前年月
        LocalDate now = LocalDate.now();
        if (year == null) year = now.getYear();
        if (month == null) month = now.getMonthValue();

        LoginUser user = RequestUtils.getLoginUser();
        AttendanceVO vo = attendanceService.getStatistics(user.getUserId(), year, month);
        return Result.success(vo);
    }

    // ==================== 考勤补卡相关 ====================

    /**
     * 获取补卡统计数据
     */
    @GetMapping("/supplement/statistics")
    public Result<Map<String, Object>> getSupplementStatistics() {
        LoginUser user = RequestUtils.getLoginUser();
        Map<String, Object> stats = attendanceService.getSupplementStatistics(user.getUserId());
        return Result.success(stats);
    }

    /**
     * 获取补卡列表
     */
    @GetMapping("/supplement/list")
    public Result<List<SupplementVO>> getSupplementList(PageDTO dto,
                                                         @RequestParam(required = false) String startDate,
                                                         @RequestParam(required = false) String endDate,
                                                         @RequestParam(required = false) Integer status) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<SupplementVO> page = attendanceService.getSupplementList(user.getUserId(), dto, startDate, endDate, status);
        return Result.success(page.getRecords(), page.getTotal());
    }

    /**
     * 申请补卡
     */
    @PostMapping("/supplement")
    public Result<Void> applySupplement(@Valid @RequestBody SupplementDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        attendanceService.applySupplement(user.getUserId(), dto);
        return Result.success();
    }

    /**
     * 撤销补卡申请
     */
    @DeleteMapping("/supplement/{id}")
    public Result<Void> cancelSupplement(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        attendanceService.cancelSupplement(user.getUserId(), id);
        return Result.success();
    }

    /**
     * 获取补卡详情
     */
    @GetMapping("/supplement/{id}")
    public Result<SupplementVO> getSupplementDetail(@PathVariable Long id) {
        SupplementVO vo = attendanceService.getSupplementDetail(id);
        return Result.success(vo);
    }
}
