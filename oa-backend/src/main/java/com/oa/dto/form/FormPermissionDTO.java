package com.oa.dto.form;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 表单权限DTO
 */
@Data
public class FormPermissionDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long templateId;

    /**
     * 可发起权限配置
     */
    private PermissionConfig canSubmit;

    /**
     * 可管理权限配置
     */
    private PermissionConfig canManage;

    /**
     * 可查看权限配置
     */
    private PermissionConfig canView;

    @Data
    public static class PermissionConfig implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 是否全员
         */
        private Boolean allUser;

        /**
         * 部门ID列表
         */
        private List<Long> deptIds;

        /**
         * 角色ID列表
         */
        private List<Long> roleIds;

        /**
         * 用户ID列表
         */
        private List<Long> userIds;
    }
}
