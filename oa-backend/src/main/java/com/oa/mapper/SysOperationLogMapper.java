package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.SysOperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 操作日志Mapper
 */
@Mapper
public interface SysOperationLogMapper extends BaseMapper<SysOperationLog> {

    /**
     * 统计指定时间范围内的活跃用户数（去重）
     */
    @Select("SELECT COUNT(DISTINCT user_id) FROM sys_operation_log WHERE create_time >= #{startTime} AND create_time <= #{endTime}")
    Long countDistinctUsers(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
