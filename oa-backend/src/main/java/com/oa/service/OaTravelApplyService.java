package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.TravelApplyDTO;
import com.oa.entity.OaTravelApply;
import com.oa.vo.TravelApplyVO;

/**
 * 出差申请服务接口
 */
public interface OaTravelApplyService extends IService<OaTravelApply> {

    /**
     * 分页查询用户出差申请
     */
    IPage<TravelApplyVO> getUserPage(Page<TravelApplyVO> page, Long userId);

    /**
     * 提交出差申请
     */
    Long submitApply(TravelApplyDTO dto, Long userId);

    /**
     * 更新出差申请
     */
    void updateApply(TravelApplyDTO dto, Long userId);

    /**
     * 删除出差申请
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取出差申请详情
     */
    TravelApplyVO getDetail(Long id);
}
