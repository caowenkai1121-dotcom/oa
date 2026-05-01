package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.TaskDTO;
import com.oa.entity.OaTask;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaTaskMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaTaskService;
import com.oa.vo.TaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 任务服务实现
 */
@Service
public class OaTaskServiceImpl implements OaTaskService {

    @Autowired
    private OaTaskMapper taskMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public TaskVO create(Long userId, TaskDTO dto) {
        OaTask task = new OaTask();
        task.setTitle(dto.getTitle());
        task.setContent(dto.getContent());
        task.setCreatorId(userId);
        task.setAssigneeId(dto.getAssigneeId());
        task.setParticipantIds(dto.getParticipantIds());
        task.setPriority(dto.getPriority() != null ? dto.getPriority() : 2);
        task.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        task.setProgress(dto.getProgress() != null ? dto.getProgress() : 0);
        task.setStartDate(dto.getStartDate());
        task.setDueDate(dto.getDueDate());
        task.setAttachments(dto.getAttachments());
        taskMapper.insert(task);
        return convertToVO(task);
    }

    @Override
    public TaskVO update(Long userId, TaskDTO dto) {
        OaTask task = taskMapper.selectById(dto.getId());
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getCreatorId().equals(userId) && !task.getAssigneeId().equals(userId)) {
            throw new BusinessException("无权修改此任务");
        }
        task.setTitle(dto.getTitle());
        task.setContent(dto.getContent());
        task.setAssigneeId(dto.getAssigneeId());
        task.setParticipantIds(dto.getParticipantIds());
        task.setPriority(dto.getPriority());
        task.setStartDate(dto.getStartDate());
        task.setDueDate(dto.getDueDate());
        task.setAttachments(dto.getAttachments());
        taskMapper.updateById(task);
        return convertToVO(task);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getCreatorId().equals(userId)) {
            throw new BusinessException("无权删除此任务");
        }
        taskMapper.deleteById(id);
    }

    @Override
    public TaskVO getById(Long id) {
        OaTask task = taskMapper.selectById(id);
        return task != null ? convertToVO(task) : null;
    }

    @Override
    public Page<TaskVO> getMyCreated(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<OaTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaTask::getCreatorId, userId);
        if (status != null) {
            wrapper.eq(OaTask::getStatus, status);
        }
        wrapper.orderByDesc(OaTask::getCreateTime);
        Page<OaTask> result = taskMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Page<TaskVO> getMyAssigned(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<OaTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaTask::getAssigneeId, userId);
        if (status != null) {
            wrapper.eq(OaTask::getStatus, status);
        }
        wrapper.orderByDesc(OaTask::getCreateTime);
        Page<OaTask> result = taskMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Page<TaskVO> getMyParticipated(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<OaTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(OaTask::getParticipantIds, userId.toString());
        if (status != null) {
            wrapper.eq(OaTask::getStatus, status);
        }
        wrapper.orderByDesc(OaTask::getCreateTime);
        Page<OaTask> result = taskMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public TaskVO updateStatus(Long userId, Long id, Integer status) {
        OaTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getCreatorId().equals(userId) && !task.getAssigneeId().equals(userId)) {
            throw new BusinessException("无权修改此任务");
        }
        task.setStatus(status);
        if (status == 2) {
            task.setProgress(100);
            task.setCompleteTime(LocalDateTime.now());
        }
        taskMapper.updateById(task);
        return convertToVO(task);
    }

    @Override
    public TaskVO updateProgress(Long userId, Long id, Integer progress) {
        OaTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (!task.getAssigneeId().equals(userId)) {
            throw new BusinessException("只有负责人可以更新进度");
        }
        task.setProgress(progress);
        if (progress >= 100) {
            task.setStatus(2);
            task.setCompleteTime(LocalDateTime.now());
        } else if (progress > 0 && task.getStatus() == 0) {
            task.setStatus(1);
        }
        taskMapper.updateById(task);
        return convertToVO(task);
    }

    private Page<TaskVO> convertPage(Page<OaTask> page) {
        Page<TaskVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private TaskVO convertToVO(OaTask task) {
        TaskVO vo = new TaskVO();
        vo.setId(task.getId());
        vo.setTitle(task.getTitle());
        vo.setContent(task.getContent());
        vo.setCreatorId(task.getCreatorId());
        vo.setAssigneeId(task.getAssigneeId());
        vo.setParticipantIds(task.getParticipantIds());
        vo.setPriority(task.getPriority());
        vo.setPriorityText(getPriorityText(task.getPriority()));
        vo.setStatus(task.getStatus());
        vo.setStatusText(getStatusText(task.getStatus()));
        vo.setProgress(task.getProgress());
        vo.setStartDate(task.getStartDate());
        vo.setDueDate(task.getDueDate());
        vo.setCompleteTime(task.getCompleteTime());
        vo.setAttachments(task.getAttachments());
        vo.setCreateTime(task.getCreateTime());
        vo.setUpdateTime(task.getUpdateTime());

        // 获取创建人姓名
        if (task.getCreatorId() != null) {
            SysUser creator = userMapper.selectById(task.getCreatorId());
            if (creator != null) vo.setCreatorName(creator.getRealName());
        }

        // 获取负责人姓名
        if (task.getAssigneeId() != null) {
            SysUser assignee = userMapper.selectById(task.getAssigneeId());
            if (assignee != null) vo.setAssigneeName(assignee.getRealName());
        }

        // 获取参与人姓名
        if (task.getParticipantIds() != null && !task.getParticipantIds().isEmpty()) {
            List<Long> ids = Arrays.stream(task.getParticipantIds().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();
            if (!ids.isEmpty()) {
                List<SysUser> users = userMapper.selectBatchIds(ids);
                vo.setParticipantNames(users.stream().map(SysUser::getRealName).collect(Collectors.joining(", ")));
            }
        }

        return vo;
    }

    private String getPriorityText(Integer priority) {
        if (priority == null) return "中";
        switch (priority) {
            case 1: return "低";
            case 2: return "中";
            case 3: return "高";
            case 4: return "紧急";
            default: return "中";
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) return "待开始";
        switch (status) {
            case 0: return "待开始";
            case 1: return "进行中";
            case 2: return "已完成";
            case 3: return "已取消";
            default: return "待开始";
        }
    }
}
