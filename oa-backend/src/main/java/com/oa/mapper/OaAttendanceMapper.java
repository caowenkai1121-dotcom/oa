package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaAttendance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 考勤Mapper
 */
@Mapper
public interface OaAttendanceMapper extends BaseMapper<OaAttendance> {

    /**
     * 根据用户ID和日期查询考勤记录
     */
    @Select("SELECT * FROM oa_attendance WHERE user_id = #{userId} AND attendance_date = #{date}")
    OaAttendance selectByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    /**
     * 查询用户某月的考勤记录
     */
    @Select("SELECT * FROM oa_attendance WHERE user_id = #{userId} AND YEAR(attendance_date) = #{year} AND MONTH(attendance_date) = #{month} ORDER BY attendance_date")
    List<OaAttendance> selectByUserIdAndMonth(@Param("userId") Long userId, @Param("year") Integer year, @Param("month") Integer month);
}
