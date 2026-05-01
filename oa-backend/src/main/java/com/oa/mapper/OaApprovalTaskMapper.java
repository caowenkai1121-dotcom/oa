package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.OaApprovalTask;
import com.oa.vo.ApprovalTaskVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 审批任务Mapper
 */
@Mapper
public interface OaApprovalTaskMapper extends BaseMapper<OaApprovalTask> {

    /**
     * 查询用户的待办任务
     */
    @Select("SELECT t.id as taskId, t.record_id, t.node_id, t.node_name, t.task_status, t.task_type, " +
            "r.business_type, r.business_id, r.title, r.content, r.applicant_id, r.applicant_name, " +
            "r.dept_name, r.urgent_level, r.status, r.form_data, r.create_time, r.submit_time " +
            "FROM oa_approval_task t " +
            "INNER JOIN oa_approval_record r ON t.record_id = r.id " +
            "WHERE t.user_id = #{userId} AND t.task_status = 0 " +
            "ORDER BY r.urgent_level DESC, r.submit_time DESC")
    IPage<ApprovalTaskVO> selectTodoPage(Page<?> page, @Param("userId") Long userId);

    /**
     * 查询用户的已办任务
     */
    @Select("SELECT t.id as taskId, t.record_id, t.node_id, t.node_name, t.task_status, t.task_type, t.action, " +
            "r.business_type, r.business_id, r.title, r.content, r.applicant_id, r.applicant_name, " +
            "r.dept_name, r.urgent_level, r.status, r.form_data, r.create_time, r.submit_time " +
            "FROM oa_approval_task t " +
            "INNER JOIN oa_approval_record r ON t.record_id = r.id " +
            "WHERE t.user_id = #{userId} AND t.task_status IN (1, 2) " +
            "ORDER BY t.finish_time DESC")
    IPage<ApprovalTaskVO> selectDonePage(Page<?> page, @Param("userId") Long userId);

    /**
     * 查询抄送给用户的任务
     */
    @Select("SELECT t.id as taskId, t.record_id, t.node_id, t.node_name, t.task_status, t.task_type, " +
            "r.business_type, r.business_id, r.title, r.content, r.applicant_id, r.applicant_name, " +
            "r.dept_name, r.urgent_level, r.status, r.form_data, r.create_time, r.submit_time " +
            "FROM oa_approval_task t " +
            "INNER JOIN oa_approval_record r ON t.record_id = r.id " +
            "WHERE t.user_id = #{userId} AND t.task_type = 2 " +
            "ORDER BY t.create_time DESC")
    IPage<ApprovalTaskVO> selectCcPage(Page<?> page, @Param("userId") Long userId);

    /**
     * 查询记录的待处理任务
     */
    @Select("SELECT * FROM oa_approval_task WHERE record_id = #{recordId} AND task_status = 0")
    List<OaApprovalTask> selectPendingByRecordId(@Param("recordId") Long recordId);

    /**
     * 查询记录的指定节点待处理任务
     */
    @Select("SELECT * FROM oa_approval_task WHERE record_id = #{recordId} AND node_id = #{nodeId} AND task_status = 0")
    List<OaApprovalTask> selectPendingByNode(@Param("recordId") Long recordId, @Param("nodeId") Long nodeId);

    /**
     * 取消记录的所有待处理任务
     */
    @Update("UPDATE oa_approval_task SET task_status = 3 WHERE record_id = #{recordId} AND task_status = 0")
    int cancelByRecordId(@Param("recordId") Long recordId);

    /**
     * 查询用户在指定记录的待办任务
     */
    @Select("SELECT * FROM oa_approval_task WHERE record_id = #{recordId} AND user_id = #{userId} AND task_status = 0")
    OaApprovalTask selectUserPendingTask(@Param("recordId") Long recordId, @Param("userId") Long userId);
}
