package com.oa.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 在线用户查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OnlineUserQueryDTO extends PageDTO {
    /**
     * 用户名
     */
    private String username;

    /**
     * 登录开始时间
     */
    private String loginStartTime;

    /**
     * 登录结束时间
     */
    private String loginEndTime;
}
