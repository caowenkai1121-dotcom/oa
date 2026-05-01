package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.MeetingDTO;
import com.oa.vo.MeetingVO;

/**
 * 会议服务接口
 */
public interface OaMeetingService {

    /**
     * 创建会议
     */
    MeetingVO create(Long userId, MeetingDTO dto);

    /**
     * 更新会议
     */
    MeetingVO update(Long userId, MeetingDTO dto);

    /**
     * 删除会议
     */
    void delete(Long userId, Long id);

    /**
     * 获取会议详情
     */
    MeetingVO getById(Long id);

    /**
     * 获取我组织的会议
     */
    Page<MeetingVO> getMyOrganized(Long userId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取我参与的会议
     */
    Page<MeetingVO> getMyAttending(Long userId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 确认参会
     */
    void confirmAttendance(Long userId, Long meetingId, Integer status);

    /**
     * 更新会议状态
     */
    MeetingVO updateStatus(Long userId, Long id, Integer status);

    /**
     * 保存会议纪要
     */
    MeetingVO saveMinutes(Long userId, Long id, String minutes);
}
