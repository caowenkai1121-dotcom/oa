package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.OnlineUserQueryDTO;
import com.oa.dto.PageDTO;
import com.oa.service.MonitorService;
import com.oa.vo.OnlineUserVO;
import com.oa.vo.OperationLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统监控控制器
 */
@RestController
@RequestMapping("/monitor")
public class MonitorController {

    @Autowired
    private MonitorService monitorService;

    // ==================== 在线用户相关 ====================

    /**
     * 获取在线用户列表
     */
    @GetMapping("/online/list")
    @PreAuthorize("hasAuthority('system:monitor')")
    public Result<List<OnlineUserVO>> getOnlineUsers(OnlineUserQueryDTO dto) {
        Page<OnlineUserVO> page = monitorService.getOnlineUsers(dto);
        return Result.success(page.getRecords(), page.getTotal());
    }

    /**
     * 获取在线用户统计
     */
    @GetMapping("/online/statistics")
    @PreAuthorize("hasAuthority('system:monitor')")
    public Result<Map<String, Object>> getOnlineStatistics() {
        return Result.success(monitorService.getOnlineStatistics());
    }

    /**
     * 强制用户下线
     */
    @PostMapping("/online/force-logout/{userId}")
    @PreAuthorize("hasAuthority('system:monitor')")
    public Result<Void> forceLogout(@PathVariable Long userId) {
        monitorService.forceLogout(userId);
        return Result.success();
    }

    /**
     * 批量强制下线
     */
    @PostMapping("/online/force-logout-batch")
    @PreAuthorize("hasAuthority('system:monitor')")
    public Result<Void> batchForceLogout(@RequestBody java.util.List<Long> userIds) {
        monitorService.batchForceLogout(userIds);
        return Result.success();
    }

    // ==================== 操作日志相关 ====================

    /**
     * 获取操作日志列表
     */
    @GetMapping("/log/list")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<List<OperationLogVO>> getOperationLogs(PageDTO dto,
                                                          @RequestParam(required = false) String module,
                                                          @RequestParam(required = false) String operationType,
                                                          @RequestParam(required = false) Integer status,
                                                          @RequestParam(required = false) String operator,
                                                          @RequestParam(required = false) String startTime,
                                                          @RequestParam(required = false) String endTime) {
        Page<OperationLogVO> page = monitorService.getOperationLogs(dto, module, operationType, status, operator, startTime, endTime);
        return Result.success(page.getRecords(), page.getTotal());
    }

    /**
     * 获取操作日志统计
     */
    @GetMapping("/log/statistics")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<Map<String, Object>> getLogStatistics() {
        return Result.success(monitorService.getLogStatistics());
    }

    /**
     * 清空操作日志
     */
    @DeleteMapping("/log/clear")
    @PreAuthorize("hasAuthority('system:log')")
    public Result<Void> clearLogs() {
        monitorService.clearLogs();
        return Result.success();
    }
}
