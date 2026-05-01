package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.OaHrEntryApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 入职申请Mapper
 */
@Mapper
public interface OaHrEntryApplyMapper extends BaseMapper<OaHrEntryApply> {
    // 继承BaseMapper即可，无需额外方法
}
