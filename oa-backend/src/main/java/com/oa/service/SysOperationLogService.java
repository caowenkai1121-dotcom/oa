package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.PageDTO;
import com.oa.entity.SysOperationLog;
import com.oa.vo.OperationLogVO;

import java.util.Map;

/**
 * 操作日志服务
 */
public interface SysOperationLogService {

    /**
     * 记录操作日志
     */
    void saveLog(SysOperationLog log);

    /**
     * 分页查询操作日志
     */
    Page<OperationLogVO> getLogList(PageDTO dto, String module, String operationType,
                                     Integer status, String operator, String startTime, String endTime);

    /**
     * 获取日志统计
     */
    Map<String, Object> getStatistics();

    /**
     * 清空日志
     */
    void clearLogs();
}
