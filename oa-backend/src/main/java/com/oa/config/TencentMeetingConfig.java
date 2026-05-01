package com.oa.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 腾讯会议配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "tencent.meeting")
public class TencentMeetingConfig {

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 应用密钥
     */
    private String appSecret;

    /**
     * 企业ID (可选，企业版需要)
     */
    private String corpId;

    /**
     * 企业密钥 (可选，企业版需要)
     */
    private String corpSecret;

    /**
     * API基础地址
     */
    private String apiBaseUrl = "https://api.meeting.qq.com";

    /**
     * 是否启用
     */
    private Boolean enabled = false;
}
