package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaMeeting;
import com.oa.entity.OaMeetingAttendee;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 会议Mapper
 */
@Mapper
public interface OaMeetingMapper extends BaseMapper<OaMeeting> {

    @Select("SELECT * FROM oa_meeting_attendee WHERE meeting_id = #{meetingId}")
    List<OaMeetingAttendee> selectAttendeesByMeetingId(@Param("meetingId") Long meetingId);

    @Insert("INSERT INTO oa_meeting_attendee (meeting_id, user_id, user_name, is_required, status, create_time) " +
            "VALUES (#{meetingId}, #{userId}, #{userName}, #{isRequired}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertAttendee(OaMeetingAttendee attendee);

    @Update("UPDATE oa_meeting_attendee SET status = #{status}, sign_time = #{signTime} WHERE id = #{id}")
    int updateAttendee(OaMeetingAttendee attendee);
}
