package com.oa.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * 用户请求
 */
@Data
public class UserDTO {
    private Long id;

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    private String password;
    private String avatar;
    private String email;
    private String phone;
    private Integer gender;
    private Integer status;
    private Long deptId;
    private Long positionId;
    private String positionName;
    private Integer userType;
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate entryDate;
}
