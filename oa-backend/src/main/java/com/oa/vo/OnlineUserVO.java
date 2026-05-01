package com.oa.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 在线用户VO
 */
@Data
public class OnlineUserVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String realName;
    private String avatar;
    private Long deptId;
    private String deptName;
    private String positionName;
    private String ipAddress;
    private String location;
    private String browser;
    private String os;
    private String deviceType;
    private String deviceInfo;
    private String loginTime;
    private Integer onlineDuration;
    private String tokenExpireTime;
}
