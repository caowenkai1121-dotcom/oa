package com.oa.controller;

import com.oa.common.Result;
import com.oa.service.TencentMeetingService;
import com.oa.vo.TencentMeetingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 腾讯会议控制器
 */
@RestController
@RequestMapping("/tencent-meeting")
public class TencentMeetingController {

    @Autowired
    private TencentMeetingService tencentMeetingService;

    /**
     * 创建会议
     */
    @PostMapping("/create")
    public Result<TencentMeetingVO> createMeeting(
            @RequestParam Long userId,
            @RequestParam String title,
            @RequestParam Long startTime,
            @RequestParam Long endTime,
            @RequestParam(required = false) String password) {
        TencentMeetingVO meeting = tencentMeetingService.createMeeting(userId, title, startTime, endTime, password);
        return Result.success("创建成功", meeting);
    }

    /**
     * 取消会议
     */
    @DeleteMapping("/{meetingId}")
    public Result<?> cancelMeeting(
            @PathVariable String meetingId,
            @RequestParam Long userId) {
        boolean success = tencentMeetingService.cancelMeeting(meetingId, userId);
        return success ? Result.success("取消成功") : Result.error("取消失败");
    }

    /**
     * 获取会议详情
     */
    @GetMapping("/{meetingId}")
    public Result<TencentMeetingVO> getMeetingDetail(@PathVariable String meetingId) {
        TencentMeetingVO meeting = tencentMeetingService.getMeetingDetail(meetingId);
        return Result.success(meeting);
    }

    /**
     * 获取会议邀请链接
     */
    @GetMapping("/{meetingId}/invite-link")
    public Result<String> getInviteLink(@PathVariable String meetingId) {
        String link = tencentMeetingService.getInviteLink(meetingId);
        return Result.success(link);
    }

    /**
     * 获取SDK签名 (用于前端SDK初始化)
     */
    @GetMapping("/sdk-signature")
    public Result<Map<String, Object>> getSdkSignature(@RequestParam Long userId) {
        Map<String, Object> signature = tencentMeetingService.getSdkSignature(userId);
        return Result.success(signature);
    }
}
