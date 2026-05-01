package com.oa.vo;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 用户信息VO
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String avatar;
    private String email;
    private String phone;
    private Integer gender;
    private Integer status;
    private Long deptId;
    private String deptName;
    private Long positionId;
    private String positionName;
    private Integer userType;
    private String remark;
    private String createTime;
    private List<Long> roleIds;
    private List<String> roleNames;
}
