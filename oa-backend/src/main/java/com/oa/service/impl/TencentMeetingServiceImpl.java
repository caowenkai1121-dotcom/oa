package com.oa.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.oa.config.TencentMeetingConfig;
import com.oa.service.TencentMeetingService;
import com.oa.vo.TencentMeetingVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * 腾讯会议服务实现
 *
 * 腾讯会议API集成说明：
 * 1. 需要在腾讯会议开放平台注册应用，获取AppId和AppSecret
 * 2. 企业版需要额外配置CorpId和CorpSecret
 * 3. 文档地址: https://cloud.tencent.com/document/product/1095
 */
@Slf4j
@Service
public class TencentMeetingServiceImpl implements TencentMeetingService {

    @Autowired
    private TencentMeetingConfig config;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public TencentMeetingVO createMeeting(Long userId, String title, Long startTime, Long endTime, String password) {
        if (!config.getEnabled()) {
            log.warn("腾讯会议未启用，返回模拟数据");
            return createMockMeeting(title, startTime, endTime, password);
        }

        try {
            String url = config.getApiBaseUrl() + "/v1/meetings";

            // 构建请求体
            JSONObject body = new JSONObject();
            body.put("userid", userId.toString());
            body.put("instanceid", 1); // 1表示PC客户端

            JSONObject meeting = new JSONObject();
            meeting.put("subject", title);
            meeting.put("start_time", startTime / 1000); // 转为秒级时间戳
            meeting.put("end_time", endTime / 1000);
            if (password != null && !password.isEmpty()) {
                meeting.put("password", password);
            }
            body.put("meeting", meeting);

            // 发送请求
            HttpHeaders headers = buildHeaders(body.toJSONString());
            HttpEntity<String> entity = new HttpEntity<>(body.toJSONString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject result = JSON.parseObject(response.getBody());
                return parseMeetingVO(result);
            } else {
                log.error("创建腾讯会议失败: {}", response.getBody());
                return createMockMeeting(title, startTime, endTime, password);
            }
        } catch (Exception e) {
            log.error("调用腾讯会议API失败", e);
            return createMockMeeting(title, startTime, endTime, password);
        }
    }

    @Override
    public boolean cancelMeeting(String meetingId, Long userId) {
        if (!config.getEnabled()) {
            return true; // 模拟模式下直接返回成功
        }

        try {
            String url = config.getApiBaseUrl() + "/v1/meetings/" + meetingId;

            JSONObject body = new JSONObject();
            body.put("userid", userId.toString());
            body.put("instanceid", 1);

            HttpHeaders headers = buildHeaders(body.toJSONString());
            HttpEntity<String> entity = new HttpEntity<>(body.toJSONString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.DELETE, entity, String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            log.error("取消腾讯会议失败", e);
            return false;
        }
    }

    @Override
    public TencentMeetingVO getMeetingDetail(String meetingId) {
        if (!config.getEnabled()) {
            TencentMeetingVO vo = new TencentMeetingVO();
            vo.setMeetingId(meetingId);
            vo.setMeetingCode(meetingId);
            vo.setStatus(1);
            vo.setStatusText("未开始");
            return vo;
        }

        try {
            String url = config.getApiBaseUrl() + "/v1/meetings/" + meetingId;

            String body = "{}";
            HttpHeaders headers = buildHeaders(body);
            HttpEntity<String> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject result = JSON.parseObject(response.getBody());
                return parseMeetingVO(result);
            }
        } catch (Exception e) {
            log.error("获取腾讯会议详情失败", e);
        }
        return null;
    }

    @Override
    public String getInviteLink(String meetingId) {
        TencentMeetingVO meeting = getMeetingDetail(meetingId);
        return meeting != null ? meeting.getJoinUrl() : null;
    }

    @Override
    public Map<String, Object> getSdkSignature(Long userId) {
        Map<String, Object> result = new HashMap<>();

        if (!config.getEnabled()) {
            // 返回模拟签名
            result.put("appId", "mock_app_id");
            result.put("signature", "mock_signature");
            result.put("nonce", UUID.randomUUID().toString().replace("-", ""));
            result.put("timestamp", System.currentTimeMillis() / 1000);
            result.put("userId", userId);
            return result;
        }

        try {
            long timestamp = System.currentTimeMillis() / 1000;
            String nonce = UUID.randomUUID().toString().replace("-", "");

            // 生成签名
            String signature = generateSignature(userId.toString(), timestamp, nonce);

            result.put("appId", config.getAppId());
            result.put("signature", signature);
            result.put("nonce", nonce);
            result.put("timestamp", timestamp);
            result.put("userId", userId);

            return result;
        } catch (Exception e) {
            log.error("生成SDK签名失败", e);
            return null;
        }
    }

    /**
     * 构建请求头
     */
    private HttpHeaders buildHeaders(String body) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        long timestamp = System.currentTimeMillis() / 1000;
        String nonce = UUID.randomUUID().toString();

        headers.set("X-TC-Action", "CreateMeeting");
        headers.set("X-TC-Version", "2021-01-01");
        headers.set("X-TC-Timestamp", String.valueOf(timestamp));
        headers.set("X-TC-Nonce", nonce);
        headers.set("AppId", config.getAppId());

        // 生成签名
        String signature = generateSignature(body, timestamp, nonce);
        headers.set("X-TC-Signature", signature);

        return headers;
    }

    /**
     * 生成签名
     */
    private String generateSignature(String data, long timestamp, String nonce) throws Exception {
        String stringToSign = config.getAppId() + timestamp + nonce + data;

        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(
            config.getAppSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);

        byte[] hash = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hash);
    }

    /**
     * 字节数组转十六进制字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

    /**
     * 解析会议VO
     */
    private TencentMeetingVO parseMeetingVO(JSONObject result) {
        TencentMeetingVO vo = new TencentMeetingVO();

        JSONObject meeting = result.getJSONObject("meeting");
        if (meeting != null) {
            vo.setMeetingId(meeting.getString("meeting_id"));
            vo.setMeetingCode(meeting.getString("meeting_code"));
            vo.setSubject(meeting.getString("subject"));
            vo.setJoinUrl(meeting.getString("join_url"));
            vo.setPassword(meeting.getString("password"));
            vo.setHostUrl(meeting.getString("host_url"));
            vo.setStartTime(meeting.getLong("start_time"));
            vo.setEndTime(meeting.getLong("end_time"));
            vo.setStatus(meeting.getInteger("status"));

            // 状态文本
            Integer status = vo.getStatus();
            if (status != null) {
                switch (status) {
                    case 1: vo.setStatusText("未开始"); break;
                    case 2: vo.setStatusText("进行中"); break;
                    case 3: vo.setStatusText("已结束"); break;
                    case 4: vo.setStatusText("已取消"); break;
                    default: vo.setStatusText("未知");
                }
            }
        }

        return vo;
    }

    /**
     * 创建模拟会议数据 (未配置API时使用)
     */
    private TencentMeetingVO createMockMeeting(String title, Long startTime, Long endTime, String password) {
        TencentMeetingVO vo = new TencentMeetingVO();

        // 生成模拟会议号 (9位数字)
        String meetingCode = String.format("%09d", new Random().nextInt(1000000000));

        vo.setMeetingId(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        vo.setMeetingCode(meetingCode);
        vo.setSubject(title);
        vo.setJoinUrl("https://meeting.tencent.com/dm/r/" + meetingCode);
        vo.setPassword(password != null ? password : String.format("%06d", new Random().nextInt(1000000)));
        vo.setStartTime(startTime);
        vo.setEndTime(endTime);
        vo.setStatus(1);
        vo.setStatusText("未开始");

        return vo;
    }
}
