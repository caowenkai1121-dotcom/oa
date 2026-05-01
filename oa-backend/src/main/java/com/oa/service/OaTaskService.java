package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.TaskDTO;
import com.oa.vo.TaskVO;

/**
 * 任务服务接口
 */
public interface OaTaskService {

    /**
     * 创建任务
     */
    TaskVO create(Long userId, TaskDTO dto);

    /**
     * 更新任务
     */
    TaskVO update(Long userId, TaskDTO dto);

    /**
     * 删除任务
     */
    void delete(Long userId, Long id);

    /**
     * 获取任务详情
     */
    TaskVO getById(Long id);

    /**
     * 获取我创建的任务
     */
    Page<TaskVO> getMyCreated(Long userId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取我负责的任务
     */
    Page<TaskVO> getMyAssigned(Long userId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取我参与的任务
     */
    Page<TaskVO> getMyParticipated(Long userId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 更新任务状态
     */
    TaskVO updateStatus(Long userId, Long id, Integer status);

    /**
     * 更新任务进度
     */
    TaskVO updateProgress(Long userId, Long id, Integer progress);
}
