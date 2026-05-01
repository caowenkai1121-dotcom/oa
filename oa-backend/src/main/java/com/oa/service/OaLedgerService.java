package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.LedgerDTO;
import com.oa.vo.LedgerVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * 台账服务接口
 */
public interface OaLedgerService {

    /**
     * 创建台账记录
     */
    LedgerVO create(Long userId, LedgerDTO dto);

    /**
     * 更新台账记录
     */
    LedgerVO update(Long userId, LedgerDTO dto);

    /**
     * 删除台账记录
     */
    void delete(Long id);

    /**
     * 获取台账详情
     */
    LedgerVO getById(Long id);

    /**
     * 分页查询台账列表
     */
    Page<LedgerVO> getPage(Integer pageNum, Integer pageSize, Integer businessType,
                           String category, LocalDate startDate, LocalDate endDate);

    /**
     * 获取收支统计
     */
    Map<String, BigDecimal> getStatistics(LocalDate startDate, LocalDate endDate);
}
