package com.oa.controller;

import com.oa.common.Result;
import com.oa.dto.ScheduleDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaScheduleService;
import com.oa.utils.RequestUtils;
import com.oa.vo.ScheduleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 日程控制器
 */
@RestController
@RequestMapping("/schedule")
public class OaScheduleController {

    @Autowired
    private OaScheduleService scheduleService;

    /**
     * 创建日程
     */
    @PostMapping
    public Result<ScheduleVO> create(@Valid @RequestBody ScheduleDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        ScheduleVO vo = scheduleService.create(user.getUserId(), dto);
        return Result.success("创建成功", vo);
    }

    /**
     * 更新日程
     */
    @PutMapping
    public Result<ScheduleVO> update(@Valid @RequestBody ScheduleDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        ScheduleVO vo = scheduleService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除日程
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        scheduleService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取日程详情
     */
    @GetMapping("/{id}")
    public Result<ScheduleVO> getById(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        ScheduleVO vo = scheduleService.getById(user.getUserId(), id);
        return Result.success(vo);
    }

    /**
     * 获取指定时间范围的日程
     */
    @GetMapping("/range")
    public Result<List<ScheduleVO>> getByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        LoginUser user = RequestUtils.getLoginUser();
        List<ScheduleVO> list = scheduleService.getByTimeRange(user.getUserId(), start, end);
        return Result.success(list);
    }

    /**
     * 获取今日日程
     */
    @GetMapping("/today")
    public Result<List<ScheduleVO>> getToday() {
        LoginUser user = RequestUtils.getLoginUser();
        List<ScheduleVO> list = scheduleService.getToday(user.getUserId());
        return Result.success(list);
    }

    /**
     * 获取指定日期的日程列表
     */
    @GetMapping("/list")
    public Result<List<ScheduleVO>> getByDate(@RequestParam String date) {
        LoginUser user = RequestUtils.getLoginUser();
        List<ScheduleVO> list = scheduleService.getByDate(user.getUserId(), date);
        return Result.success(list);
    }
}
