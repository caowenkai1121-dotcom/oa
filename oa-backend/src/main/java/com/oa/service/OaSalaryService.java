package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.SalaryDTO;
import com.oa.vo.SalaryVO;

/**
 * 薪资服务接口
 */
public interface OaSalaryService {

    /**
     * 创建薪资记录
     */
    SalaryVO create(Long userId, SalaryDTO dto);

    /**
     * 更新薪资记录
     */
    SalaryVO update(Long userId, SalaryDTO dto);

    /**
     * 删除薪资记录
     */
    void delete(Long userId, Long id);

    /**
     * 获取薪资详情
     */
    SalaryVO getById(Long id);

    /**
     * 分页查询薪资列表(管理员)
     */
    Page<SalaryVO> getPage(Integer pageNum, Integer pageSize, Long userId, Integer year, Integer month);

    /**
     * 获取我的薪资列表
     */
    Page<SalaryVO> getMySalary(Long userId, Integer pageNum, Integer pageSize, Integer year, Integer month);

    /**
     * 发放薪资
     */
    void publish(Long userId, Long id);

    /**
     * 批量发放薪资
     */
    void batchPublish(Long userId, Integer year, Integer month);
}
