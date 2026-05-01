package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaTraining;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 培训Mapper
 */
@Mapper
public interface OaTrainingMapper extends BaseMapper<OaTraining> {

    @Select("SELECT * FROM oa_training_participant WHERE training_id = #{trainingId}")
    List<com.oa.entity.OaTrainingParticipant> selectParticipantsByTrainingId(@Param("trainingId") Long trainingId);

    @Select("SELECT * FROM oa_training_participant WHERE training_id = #{trainingId} AND user_id = #{userId}")
    com.oa.entity.OaTrainingParticipant selectParticipant(@Param("trainingId") Long trainingId, @Param("userId") Long userId);

    @Insert("INSERT INTO oa_training_participant (training_id, user_id, user_name, sign_status, sign_time, create_time) " +
            "VALUES (#{trainingId}, #{userId}, #{userName}, #{signStatus}, #{signTime}, NOW())")
    void insertParticipant(com.oa.entity.OaTrainingParticipant participant);

    @Update("UPDATE oa_training_participant SET sign_status = #{signStatus}, sign_time = #{signTime} " +
            "WHERE training_id = #{trainingId} AND user_id = #{userId}")
    void updateParticipant(com.oa.entity.OaTrainingParticipant participant);
}
