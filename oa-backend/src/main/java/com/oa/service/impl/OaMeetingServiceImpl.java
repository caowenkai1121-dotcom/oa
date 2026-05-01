package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.MeetingDTO;
import com.oa.entity.OaMeeting;
import com.oa.entity.OaMeetingAttendee;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaMeetingMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaMeetingService;
import com.oa.service.TencentMeetingService;
import com.oa.vo.MeetingVO;
import com.oa.vo.TencentMeetingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * 会议服务实现
 */
@Service
public class OaMeetingServiceImpl implements OaMeetingService {

    @Autowired
    private OaMeetingMapper meetingMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private TencentMeetingService tencentMeetingService;

    @Override
    @Transactional
    public MeetingVO create(Long userId, MeetingDTO dto) {
        SysUser user = userMapper.selectById(userId);

        OaMeeting meeting = new OaMeeting();
        meeting.setTitle(dto.getTitle());
        meeting.setContent(dto.getContent());
        meeting.setOrganizerId(userId);
        meeting.setOrganizerName(user.getRealName());
        meeting.setLocation(dto.getLocation());
        meeting.setStartTime(dto.getStartTime());
        meeting.setEndTime(dto.getEndTime());
        meeting.setAttachments(dto.getAttachments());
        meeting.setStatus(0);

        // 处理线上会议
        if (dto.getIsOnline() != null && dto.getIsOnline() == 1) {
            meeting.setIsOnline(1);
            meeting.setPlatform(dto.getPlatform() != null ? dto.getPlatform() : "tencent");

            // 调用腾讯会议API创建会议
            if ("tencent".equals(meeting.getPlatform())) {
                long startTime = dto.getStartTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                long endTime = dto.getEndTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

                TencentMeetingVO tencentMeeting = tencentMeetingService.createMeeting(
                    userId, dto.getTitle(), startTime, endTime, null);

                if (tencentMeeting != null) {
                    meeting.setMeetingId(tencentMeeting.getMeetingId());
                    meeting.setMeetingCode(tencentMeeting.getMeetingCode());
                    meeting.setMeetingLink(tencentMeeting.getJoinUrl());
                    meeting.setMeetingPassword(tencentMeeting.getPassword());
                }
            }
        } else {
            meeting.setIsOnline(0);
        }

        meetingMapper.insert(meeting);

        // 添加参会人
        if (dto.getAttendeeIds() != null && !dto.getAttendeeIds().isEmpty()) {
            for (Long attendeeId : dto.getAttendeeIds()) {
                SysUser attendee = userMapper.selectById(attendeeId);
                if (attendee != null) {
                    OaMeetingAttendee attendeeEntity = new OaMeetingAttendee();
                    attendeeEntity.setMeetingId(meeting.getId());
                    attendeeEntity.setUserId(attendeeId);
                    attendeeEntity.setUserName(attendee.getRealName());
                    attendeeEntity.setIsRequired(dto.getIsRequired() != null ? dto.getIsRequired() : 1);
                    attendeeEntity.setStatus(0);
                    meetingMapper.insertAttendee(attendeeEntity);
                }
            }
        }

        return convertToVO(meeting);
    }

    @Override
    @Transactional
    public MeetingVO update(Long userId, MeetingDTO dto) {
        OaMeeting meeting = meetingMapper.selectById(dto.getId());
        if (meeting == null) {
            throw new BusinessException("会议不存在");
        }
        if (!meeting.getOrganizerId().equals(userId)) {
            throw new BusinessException("无权修改此会议");
        }

        meeting.setTitle(dto.getTitle());
        meeting.setContent(dto.getContent());
        meeting.setLocation(dto.getLocation());
        meeting.setStartTime(dto.getStartTime());
        meeting.setEndTime(dto.getEndTime());
        meeting.setAttachments(dto.getAttachments());
        meetingMapper.updateById(meeting);

        return convertToVO(meeting);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaMeeting meeting = meetingMapper.selectById(id);
        if (meeting == null) {
            throw new BusinessException("会议不存在");
        }
        if (!meeting.getOrganizerId().equals(userId)) {
            throw new BusinessException("无权删除此会议");
        }
        meetingMapper.deleteById(id);
    }

    @Override
    public MeetingVO getById(Long id) {
        OaMeeting meeting = meetingMapper.selectById(id);
        return meeting != null ? convertToVO(meeting) : null;
    }

    @Override
    public Page<MeetingVO> getMyOrganized(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<OaMeeting> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaMeeting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaMeeting::getOrganizerId, userId);
        if (status != null) {
            wrapper.eq(OaMeeting::getStatus, status);
        }
        wrapper.orderByDesc(OaMeeting::getCreateTime);
        Page<OaMeeting> result = meetingMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Page<MeetingVO> getMyAttending(Long userId, Integer pageNum, Integer pageSize, Integer status) {
        Page<OaMeeting> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaMeeting> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("id IN (SELECT meeting_id FROM oa_meeting_attendee WHERE user_id = {0})", userId);
        if (status != null) {
            wrapper.eq(OaMeeting::getStatus, status);
        }
        wrapper.orderByDesc(OaMeeting::getCreateTime);
        Page<OaMeeting> result = meetingMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public void confirmAttendance(Long userId, Long meetingId, Integer status) {
        List<OaMeetingAttendee> attendees = meetingMapper.selectAttendeesByMeetingId(meetingId);
        OaMeetingAttendee attendee = attendees.stream()
                .filter(a -> a.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
        if (attendee == null) {
            throw new BusinessException("您不是此会议的参会人");
        }
        attendee.setStatus(status);
        meetingMapper.updateAttendee(attendee);
    }

    @Override
    public MeetingVO updateStatus(Long userId, Long id, Integer status) {
        OaMeeting meeting = meetingMapper.selectById(id);
        if (meeting == null) {
            throw new BusinessException("会议不存在");
        }
        if (!meeting.getOrganizerId().equals(userId)) {
            throw new BusinessException("无权修改此会议");
        }
        meeting.setStatus(status);
        meetingMapper.updateById(meeting);
        return convertToVO(meeting);
    }

    @Override
    public MeetingVO saveMinutes(Long userId, Long id, String minutes) {
        OaMeeting meeting = meetingMapper.selectById(id);
        if (meeting == null) {
            throw new BusinessException("会议不存在");
        }
        if (!meeting.getOrganizerId().equals(userId)) {
            throw new BusinessException("无权保存会议纪要");
        }
        meeting.setMinutes(minutes);
        meetingMapper.updateById(meeting);
        return convertToVO(meeting);
    }

    private Page<MeetingVO> convertPage(Page<OaMeeting> page) {
        Page<MeetingVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private MeetingVO convertToVO(OaMeeting meeting) {
        MeetingVO vo = new MeetingVO();
        vo.setId(meeting.getId());
        vo.setTitle(meeting.getTitle());
        vo.setContent(meeting.getContent());
        vo.setOrganizerId(meeting.getOrganizerId());
        vo.setOrganizerName(meeting.getOrganizerName());
        vo.setLocation(meeting.getLocation());
        vo.setStartTime(meeting.getStartTime());
        vo.setEndTime(meeting.getEndTime());
        vo.setAttachments(meeting.getAttachments());
        vo.setMinutes(meeting.getMinutes());
        vo.setStatus(meeting.getStatus());
        vo.setStatusText(getStatusText(meeting.getStatus()));
        vo.setCreateTime(meeting.getCreateTime());

        // 线上会议信息
        vo.setIsOnline(meeting.getIsOnline());
        vo.setPlatform(meeting.getPlatform());
        vo.setMeetingId(meeting.getMeetingId());
        vo.setMeetingCode(meeting.getMeetingCode());
        vo.setMeetingLink(meeting.getMeetingLink());
        vo.setMeetingPassword(meeting.getMeetingPassword());
        vo.setExternalAttendees(meeting.getExternalAttendees());

        // 获取参会人
        List<OaMeetingAttendee> attendees = meetingMapper.selectAttendeesByMeetingId(meeting.getId());
        List<MeetingVO.AttendeeVO> attendeeVOs = new ArrayList<>();
        for (OaMeetingAttendee a : attendees) {
            MeetingVO.AttendeeVO avo = new MeetingVO.AttendeeVO();
            avo.setId(a.getId());
            avo.setUserId(a.getUserId());
            avo.setUserName(a.getUserName());
            avo.setIsRequired(a.getIsRequired());
            avo.setStatus(a.getStatus());
            avo.setStatusText(getAttendeeStatusText(a.getStatus()));
            avo.setSignTime(a.getSignTime());
            attendeeVOs.add(avo);
        }
        vo.setAttendees(attendeeVOs);

        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "待开始";
        switch (status) {
            case 0: return "待开始";
            case 1: return "进行中";
            case 2: return "已结束";
            case 3: return "已取消";
            default: return "待开始";
        }
    }

    private String getAttendeeStatusText(Integer status) {
        if (status == null) return "待确认";
        switch (status) {
            case 0: return "待确认";
            case 1: return "已确认";
            case 2: return "已拒绝";
            default: return "待确认";
        }
    }
}
