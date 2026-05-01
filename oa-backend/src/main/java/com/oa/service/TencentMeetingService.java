package com.oa.service;

import com.oa.vo.TencentMeetingVO;

import java.util.Map;

/**
 * 腾讯会议服务接口
 */
public interface TencentMeetingService {

    /**
     * 创建会议
     * @param userId 用户ID
     * @param title 会议主题
     * @param startTime 开始时间 (毫秒时间戳)
     * @param endTime 结束时间 (毫秒时间戳)
     * @param password 会议密码 (可选)
     * @return 会议信息
     */
    TencentMeetingVO createMeeting(Long userId, String title, Long startTime, Long endTime, String password);

    /**
     * 取消会议
     * @param meetingId 会议ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean cancelMeeting(String meetingId, Long userId);

    /**
     * 获取会议详情
     * @param meetingId 会议ID
     * @return 会议信息
     */
    TencentMeetingVO getMeetingDetail(String meetingId);

    /**
     * 获取会议邀请链接
     * @param meetingId 会议ID
     * @return 邀请链接
     */
    String getInviteLink(String meetingId);

    /**
     * 获取用户SDK签名 (用于前端SDK初始化)
     * @param userId 用户ID
     * @return 签名信息
     */
    Map<String, Object> getSdkSignature(Long userId);
}
