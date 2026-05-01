package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.TrainingDTO;
import com.oa.vo.TrainingVO;

/**
 * 培训服务接口
 */
public interface OaTrainingService {

    /**
     * 创建培训
     */
    TrainingVO create(Long userId, TrainingDTO dto);

    /**
     * 更新培训
     */
    TrainingVO update(Long userId, TrainingDTO dto);

    /**
     * 删除培训
     */
    void delete(Long userId, Long id);

    /**
     * 获取培训详情
     */
    TrainingVO getById(Long id);

    /**
     * 分页查询培训列表
     */
    Page<TrainingVO> getPage(Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取我参与的培训
     */
    Page<TrainingVO> getMyTraining(Long userId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 签到
     */
    void sign(Long userId, Long trainingId);

    /**
     * 更新培训状态
     */
    TrainingVO updateStatus(Long userId, Long id, Integer status);
}
