package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 日程Mapper
 */
@Mapper
public interface OaScheduleMapper extends BaseMapper<OaSchedule> {

    /**
     * 查询用户指定时间范围内的日程
     */
    @Select("SELECT * FROM oa_schedule WHERE user_id = #{userId} AND deleted = 0 " +
            "AND ((start_time BETWEEN #{start} AND #{end}) OR (end_time BETWEEN #{start} AND #{end}) " +
            "OR (start_time <= #{start} AND end_time >= #{end})) ORDER BY start_time")
    List<OaSchedule> selectByUserIdAndTimeRange(@Param("userId") Long userId,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
