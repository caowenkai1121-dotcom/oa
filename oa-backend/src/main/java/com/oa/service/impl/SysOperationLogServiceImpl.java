package com.oa.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.PageDTO;
import com.oa.entity.SysOperationLog;
import com.oa.mapper.SysOperationLogMapper;
import com.oa.service.SysOperationLogService;
import com.oa.vo.OperationLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 操作日志服务实现
 */
@Service
public class SysOperationLogServiceImpl implements SysOperationLogService {

    @Autowired
    private SysOperationLogMapper logMapper;

    // 模块名称映射
    private static final Map<String, String> MODULE_NAMES = new HashMap<>();
    static {
        MODULE_NAMES.put("user", "用户管理");
        MODULE_NAMES.put("role", "角色管理");
        MODULE_NAMES.put("permission", "权限管理");
        MODULE_NAMES.put("dept", "部门管理");
        MODULE_NAMES.put("position", "岗位管理");
        MODULE_NAMES.put("config", "系统配置");
        MODULE_NAMES.put("monitor", "系统监控");
        MODULE_NAMES.put("log", "操作日志");
        MODULE_NAMES.put("employee", "员工管理");
        MODULE_NAMES.put("contacts", "通讯录");
        MODULE_NAMES.put("approval", "审批流程");
        MODULE_NAMES.put("leave", "请假申请");
        MODULE_NAMES.put("overtime", "加班申请");
        MODULE_NAMES.put("travel", "出差申请");
        MODULE_NAMES.put("expense", "报销申请");
        MODULE_NAMES.put("purchase", "采购申请");
        MODULE_NAMES.put("document", "公文管理");
        MODULE_NAMES.put("schedule", "日程管理");
        MODULE_NAMES.put("task", "任务管理");
        MODULE_NAMES.put("meeting", "会议管理");
        MODULE_NAMES.put("file", "文件管理");
        MODULE_NAMES.put("attendance", "考勤管理");
        MODULE_NAMES.put("salary", "薪资管理");
        MODULE_NAMES.put("training", "培训管理");
        MODULE_NAMES.put("invoice", "发票管理");
        MODULE_NAMES.put("ledger", "财务台账");
        MODULE_NAMES.put("auth", "认证登录");
        MODULE_NAMES.put("login", "登录登出");
    }

    // 操作类型映射
    private static final Map<String, String> OPERATION_TYPES = new HashMap<>();
    static {
        OPERATION_TYPES.put("add", "新增");
        OPERATION_TYPES.put("create", "新增");
        OPERATION_TYPES.put("update", "修改");
        OPERATION_TYPES.put("edit", "修改");
        OPERATION_TYPES.put("delete", "删除");
        OPERATION_TYPES.put("remove", "删除");
        OPERATION_TYPES.put("query", "查询");
        OPERATION_TYPES.put("list", "查询");
        OPERATION_TYPES.put("get", "查询");
        OPERATION_TYPES.put("export", "导出");
        OPERATION_TYPES.put("import", "导入");
        OPERATION_TYPES.put("login", "登录");
        OPERATION_TYPES.put("logout", "登出");
        OPERATION_TYPES.put("submit", "提交");
        OPERATION_TYPES.put("approve", "审批");
        OPERATION_TYPES.put("reject", "拒绝");
    }

    @Override
    public void saveLog(SysOperationLog log) {
        if (log.getCreateTime() == null) {
            log.setCreateTime(LocalDateTime.now());
        }
        logMapper.insert(log);
    }

    @Override
    public Page<OperationLogVO> getLogList(PageDTO dto, String module, String operationType,
                                            Integer status, String operator, String startTime, String endTime) {
        Page<SysOperationLog> page = new Page<>(dto.getPageNum(), dto.getPageSize());

        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();

        // 模块过滤
        if (StrUtil.isNotBlank(module)) {
            wrapper.like(SysOperationLog::getModule, module);
        }

        // 操作类型过滤
        if (StrUtil.isNotBlank(operationType)) {
            wrapper.like(SysOperationLog::getOperation, operationType);
        }

        // 状态过滤
        if (status != null) {
            wrapper.eq(SysOperationLog::getStatus, status);
        }

        // 操作人过滤
        if (StrUtil.isNotBlank(operator)) {
            wrapper.like(SysOperationLog::getUsername, operator);
        }

        // 时间范围
        if (StrUtil.isNotBlank(startTime)) {
            wrapper.ge(SysOperationLog::getCreateTime, LocalDateTime.parse(startTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (StrUtil.isNotBlank(endTime)) {
            wrapper.le(SysOperationLog::getCreateTime, LocalDateTime.parse(endTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        // 按时间倒序
        wrapper.orderByDesc(SysOperationLog::getCreateTime);

        Page<SysOperationLog> result = logMapper.selectPage(page, wrapper);

        // 转换为VO
        Page<OperationLogVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<OperationLogVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    private OperationLogVO convertToVO(SysOperationLog log) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(log.getId());
        vo.setModule(log.getModule());
        vo.setModuleText(getModuleText(log.getModule()));
        vo.setOperationType(log.getOperation());
        vo.setOperationTypeText(getOperationText(log.getOperation()));
        vo.setTitle(getModuleText(log.getModule()) + getOperationText(log.getOperation()));
        vo.setOperatorId(log.getUserId());
        vo.setOperatorUsername(log.getUsername());
        vo.setOperatorName(log.getUsername());
        vo.setIpAddress(log.getIp());
        vo.setLocation("未知");
        vo.setBrowser("未知");
        vo.setOs("未知");
        vo.setRequestMethod("未知");
        vo.setRequestUrl(log.getMethod());
        vo.setRequestParams(log.getParams());
        vo.setResponseResult(null);
        vo.setStatus(log.getStatus());
        vo.setStatusText(log.getStatus() == 1 ? "成功" : "失败");
        vo.setErrorMsg(log.getErrorMsg());
        vo.setDuration(log.getDuration());
        vo.setCreateTime(log.getCreateTime() != null ?
                log.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        return vo;
    }

    private String getModuleText(String module) {
        if (module == null) return "其他";
        return MODULE_NAMES.getOrDefault(module.toLowerCase(), module);
    }

    private String getOperationText(String operation) {
        if (operation == null) return "操作";
        return OPERATION_TYPES.getOrDefault(operation.toLowerCase(), operation);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.of(23, 59, 59));

        try {
            // 今日操作数
            Long todayCount = logMapper.selectCount(new LambdaQueryWrapper<SysOperationLog>()
                    .ge(SysOperationLog::getCreateTime, todayStart)
                    .le(SysOperationLog::getCreateTime, todayEnd));
            stats.put("todayCount", todayCount != null ? todayCount : 0L);

            // 成功次数
            Long successCount = logMapper.selectCount(new LambdaQueryWrapper<SysOperationLog>()
                    .ge(SysOperationLog::getCreateTime, todayStart)
                    .le(SysOperationLog::getCreateTime, todayEnd)
                    .eq(SysOperationLog::getStatus, 1));
            stats.put("successCount", successCount != null ? successCount : 0L);

            // 失败次数
            Long today = stats.get("todayCount") != null ? (Long) stats.get("todayCount") : 0L;
            Long success = stats.get("successCount") != null ? (Long) stats.get("successCount") : 0L;
            stats.put("failCount", today - success);

            // 活跃用户数 - 使用自定义查询获取去重用户数
            Long activeUsers = logMapper.countDistinctUsers(todayStart, todayEnd);
            stats.put("activeUsers", activeUsers != null ? activeUsers : 0L);
        } catch (Exception e) {
            // 如果出错，返回默认值
            stats.put("todayCount", 0L);
            stats.put("successCount", 0L);
            stats.put("failCount", 0L);
            stats.put("activeUsers", 0L);
        }

        return stats;
    }

    @Override
    public void clearLogs() {
        logMapper.delete(new LambdaQueryWrapper<>());
    }
}
