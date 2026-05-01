package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 消息Mapper
 */
@Mapper
public interface OaMessageMapper extends BaseMapper<OaMessage> {

    @Update("UPDATE oa_message SET is_read = 1, read_time = NOW() WHERE id = #{id}")
    void markAsRead(@Param("id") Long id);

    @Update("UPDATE oa_message SET is_read = 1, read_time = NOW() WHERE user_id = #{userId} AND is_read = 0")
    void markAllAsRead(@Param("userId") Long userId);
}
