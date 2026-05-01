package com.oa.common;

import lombok.Getter;

/**
 * 响应状态码
 * 错误码规范：
 * - 200: 成功
 * - 400-499: 客户端错误
 * - 500-599: 服务端错误
 * - 1000-1999: 用户模块错误
 * - 2000-2999: 数据模块错误
 * - 3000-3999: 审批模块错误
 * - 4000-4999: 人事模块错误
 * - 5000-5999: 系统模块错误
 */
@Getter
public enum ResultCode {
    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有相关权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),
    PARAM_VALID_ERROR(422, "参数验证失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),

    // 服务端错误 5xx
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),
    GATEWAY_TIMEOUT(504, "网关超时"),

    // 用户模块错误 1xxx
    USERNAME_EXISTS(1001, "用户名已存在"),
    USER_DISABLED(1002, "用户已被禁用"),
    PASSWORD_ERROR(1003, "密码错误"),
    OLD_PASSWORD_ERROR(1004, "原密码错误"),
    LOGIN_ERROR(1005, "登录失败"),
    USER_NOT_FOUND(1006, "用户不存在"),
    PHONE_EXISTS(1007, "手机号已注册"),
    EMAIL_EXISTS(1008, "邮箱已注册"),
    VERIFICATION_CODE_ERROR(1009, "验证码错误"),
    VERIFICATION_CODE_EXPIRED(1010, "验证码已过期"),
    ACCOUNT_LOCKED(1011, "账号已被锁定"),
    TOKEN_EXPIRED(1012, "Token已过期"),
    TOKEN_INVALID(1013, "Token无效"),

    // 数据模块错误 2xxx
    DATA_EXISTS(2001, "数据已存在"),
    DATA_NOT_EXISTS(2002, "数据不存在"),
    DATA_IN_USE(2003, "数据正在使用中，无法删除"),
    DATA_SAVE_ERROR(2004, "数据保存失败"),
    DATA_UPDATE_ERROR(2005, "数据更新失败"),
    DATA_DELETE_ERROR(2006, "数据删除失败"),
    DATA_IMPORT_ERROR(2007, "数据导入失败"),
    DATA_EXPORT_ERROR(2008, "数据导出失败"),
    FILE_UPLOAD_ERROR(2009, "文件上传失败"),
    FILE_TOO_LARGE(2010, "文件大小超过限制"),
    FILE_TYPE_ERROR(2011, "文件类型不支持"),

    // 审批模块错误 3xxx
    FLOW_NOT_FOUND(3001, "审批流程不存在"),
    FLOW_DISABLED(3002, "审批流程已禁用"),
    NODE_NOT_FOUND(3003, "审批节点不存在"),
    APPROVAL_NOT_PENDING(3004, "审批已处理，无法重复操作"),
    APPROVAL_NO_PERMISSION(3005, "无权处理此审批"),
    APPROVAL_WITHDRAW_ERROR(3006, "撤回失败"),
    APPROVAL_TIMEOUT(3007, "审批已超时"),
    RECORD_NOT_FOUND(3008, "审批记录不存在"),
    FLOW_CONFIG_ERROR(3009, "流程配置错误"),
    APPROVER_NOT_FOUND(3010, "未找到审批人"),
    FLOW_ALREADY_EXISTS(3011, "流程已存在"),

    // 人事模块错误 4xxx
    EMPLOYEE_NOT_FOUND(4001, "员工不存在"),
    ATTENDANCE_ALREADY_CLOCKED(4002, "今日已打卡"),
    ATTENDANCE_NOT_CLOCKED(4003, "请先完成上班打卡"),
    LEAVE_BALANCE_NOT_ENOUGH(4004, "假期余额不足"),
    SALARY_ALREADY_PUBLISHED(4005, "薪资已发放，无法修改"),
    TRAINING_NOT_FOUND(4006, "培训记录不存在"),
    CONTRACT_NOT_FOUND(4007, "合同不存在"),
    CONTRACT_EXPIRED(4008, "合同已过期"),

    // 系统模块错误 5xxx
    DEPT_NOT_FOUND(5001, "部门不存在"),
    DEPT_HAS_CHILDREN(5002, "存在子部门，无法删除"),
    DEPT_HAS_USERS(5003, "部门下存在用户，无法删除"),
    ROLE_NOT_FOUND(5004, "角色不存在"),
    ROLE_IN_USE(5005, "角色正在使用中"),
    PERMISSION_DENIED(5006, "权限不足"),
    MENU_NOT_FOUND(5007, "菜单不存在"),
    DICT_NOT_FOUND(5008, "字典项不存在"),
    CONFIG_ERROR(5009, "系统配置错误"),
    OPERATION_LOG_ERROR(5010, "操作日志记录失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
