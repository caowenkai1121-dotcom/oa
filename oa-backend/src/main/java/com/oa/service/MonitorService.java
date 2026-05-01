package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.OnlineUserQueryDTO;
import com.oa.dto.PageDTO;
import com.oa.vo.OnlineUserVO;
import com.oa.vo.OperationLogVO;

import java.util.List;
import java.util.Map;

/**
 * 系统监控服务接口
 */
public interface MonitorService {

    /**
     * 获取在线用户列表
     */
    Page<OnlineUserVO> getOnlineUsers(OnlineUserQueryDTO dto);

    /**
     * 获取在线用户统计
     */
    Map<String, Object> getOnlineStatistics();

    /**
     * 强制用户下线
     */
    void forceLogout(Long userId);

    /**
     * 批量强制下线
     */
    void batchForceLogout(List<Long> userIds);

    /**
     * 获取操作日志列表
     */
    Page<OperationLogVO> getOperationLogs(PageDTO dto, String module, String operationType,
                                          Integer status, String operator, String startTime, String endTime);

    /**
     * 获取操作日志统计
     */
    Map<String, Object> getLogStatistics();

    /**
     * 清空操作日志
     */
    void clearLogs();
}
