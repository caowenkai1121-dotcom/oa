package com.oa.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.OnlineUserQueryDTO;
import com.oa.dto.PageDTO;
import com.oa.entity.SysDepartment;
import com.oa.entity.SysUser;
import com.oa.mapper.SysDepartmentMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.MonitorService;
import com.oa.service.SysOperationLogService;
import com.oa.vo.OnlineUserVO;
import com.oa.vo.OperationLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 系统监控服务实现
 */
@Service
public class MonitorServiceImpl implements MonitorService {

    private static final String ONLINE_USER_KEY = "online:user:";
    private static final String ONLINE_USER_SET_KEY = "online:users";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysDepartmentMapper deptMapper;

    @Autowired
    private SysOperationLogService logService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @SuppressWarnings("unchecked")
    public Page<OnlineUserVO> getOnlineUsers(OnlineUserQueryDTO dto) {
        // 从Redis获取在线用户
        Set<Object> onlineUserIds = redisTemplate.opsForSet().members(ONLINE_USER_SET_KEY);
        if (onlineUserIds == null || onlineUserIds.isEmpty()) {
            return new Page<>(dto.getPageNum(), dto.getPageSize(), 0);
        }

        List<OnlineUserVO> allUsers = new ArrayList<>();
        for (Object userId : onlineUserIds) {
            Object userObj = redisTemplate.opsForValue().get(ONLINE_USER_KEY + userId);
            if (userObj != null) {
                try {
                    // Redis反序列化返回LinkedHashMap，需要转换
                    OnlineUserVO user = objectMapper.convertValue(userObj, OnlineUserVO.class);
                    allUsers.add(user);
                } catch (Exception e) {
                    // 转换失败时跳过
                }
            }
        }

        // 按用户名过滤
        if (StrUtil.isNotBlank(dto.getUsername())) {
            String username = dto.getUsername().toLowerCase();
            allUsers = allUsers.stream()
                    .filter(u -> u.getUsername() != null && u.getUsername().toLowerCase().contains(username))
                    .collect(Collectors.toList());
        }

        // 按部门过滤
        if (dto.getDeptId() != null) {
            allUsers = allUsers.stream()
                    .filter(u -> dto.getDeptId().equals(u.getDeptId()))
                    .collect(Collectors.toList());
        }

        // 按关键词过滤
        if (StrUtil.isNotBlank(dto.getKeyword())) {
            String keyword = dto.getKeyword().toLowerCase();
            allUsers = allUsers.stream()
                    .filter(u -> (u.getUsername() != null && u.getUsername().toLowerCase().contains(keyword)) ||
                            (u.getRealName() != null && u.getRealName().toLowerCase().contains(keyword)))
                    .collect(Collectors.toList());
        }

        // 分页
        int total = allUsers.size();
        int start = (dto.getPageNum() - 1) * dto.getPageSize();
        int end = Math.min(start + dto.getPageSize(), total);

        Page<OnlineUserVO> page = new Page<>(dto.getPageNum(), dto.getPageSize(), total);
        if (start < total) {
            page.setRecords(allUsers.subList(start, end));
        }

        return page;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> getOnlineStatistics() {
        Map<String, Object> stats = new HashMap<>();

        Set<Object> onlineUserIds = redisTemplate.opsForSet().members(ONLINE_USER_SET_KEY);
        int onlineCount = onlineUserIds != null ? onlineUserIds.size() : 0;

        // 统计设备类型
        int pcCount = 0;
        int mobileCount = 0;
        int totalDuration = 0;

        if (onlineUserIds != null && !onlineUserIds.isEmpty()) {
            for (Object userId : onlineUserIds) {
                Object userObj = redisTemplate.opsForValue().get(ONLINE_USER_KEY + userId);
                if (userObj != null) {
                    try {
                        OnlineUserVO user = objectMapper.convertValue(userObj, OnlineUserVO.class);
                        if ("mobile".equals(user.getDeviceType())) {
                            mobileCount++;
                        } else {
                            pcCount++;
                        }
                        if (user.getOnlineDuration() != null) {
                            totalDuration += user.getOnlineDuration();
                        }
                    } catch (Exception e) {
                        // 转换失败时跳过
                    }
                }
            }
        }

        stats.put("onlineCount", onlineCount);
        stats.put("pcCount", pcCount);
        stats.put("mobileCount", mobileCount);
        stats.put("avgOnlineTime", onlineCount > 0 ? totalDuration / onlineCount : 0);

        return stats;
    }

    @Override
    public void forceLogout(Long userId) {
        // 从Redis删除用户登录信息
        redisTemplate.delete(ONLINE_USER_KEY + userId);
        redisTemplate.opsForSet().remove(ONLINE_USER_SET_KEY, userId);
    }

    @Override
    public void batchForceLogout(List<Long> userIds) {
        for (Long userId : userIds) {
            forceLogout(userId);
        }
    }

    @Override
    public Page<OperationLogVO> getOperationLogs(PageDTO dto, String module, String operationType,
                                                  Integer status, String operator, String startTime, String endTime) {
        return logService.getLogList(dto, module, operationType, status, operator, startTime, endTime);
    }

    @Override
    public Map<String, Object> getLogStatistics() {
        return logService.getStatistics();
    }

    @Override
    public void clearLogs() {
        logService.clearLogs();
    }
}
