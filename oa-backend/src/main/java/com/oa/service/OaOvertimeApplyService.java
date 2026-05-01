package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.OvertimeApplyDTO;
import com.oa.entity.OaOvertimeApply;
import com.oa.vo.OvertimeApplyVO;

/**
 * 加班申请服务接口
 */
public interface OaOvertimeApplyService extends IService<OaOvertimeApply> {

    /**
     * 分页查询用户加班申请
     */
    IPage<OvertimeApplyVO> getUserPage(Page<OvertimeApplyVO> page, Long userId);

    /**
     * 提交加班申请
     */
    Long submitApply(OvertimeApplyDTO dto, Long userId);

    /**
     * 更新加班申请
     */
    void updateApply(OvertimeApplyDTO dto, Long userId);

    /**
     * 删除加班申请
     */
    void deleteApply(Long id, Long userId);

    /**
     * 获取加班申请详情
     */
    OvertimeApplyVO getDetail(Long id);
}
