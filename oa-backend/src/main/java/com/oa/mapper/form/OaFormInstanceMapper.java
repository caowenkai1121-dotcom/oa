package com.oa.mapper.form;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.entity.form.OaFormInstance;
import com.oa.vo.form.FormInstanceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 表单实例Mapper
 */
@Mapper
public interface OaFormInstanceMapper extends BaseMapper<OaFormInstance> {

    /**
     * 分页查询表单实例
     */
    @Select("<script>" +
            "SELECT i.*, t.form_name as template_name, t.form_code as template_code, " +
            "t.category_id, c.category_name " +
            "FROM oa_form_instance i " +
            "LEFT JOIN oa_form_template t ON i.template_id = t.id " +
            "LEFT JOIN oa_form_category c ON t.category_id = c.id " +
            "WHERE i.deleted = 0 " +
            "<if test='templateId != null'> AND i.template_id = #{templateId} </if>" +
            "<if test='categoryId != null'> AND t.category_id = #{categoryId} </if>" +
            "<if test='formNo != null and formNo != \"\"'> AND i.form_no LIKE CONCAT('%',#{formNo},'%') </if>" +
            "<if test='title != null and title != \"\"'> AND i.title LIKE CONCAT('%',#{title},'%') </if>" +
            "<if test='applicantId != null'> AND i.applicant_id = #{applicantId} </if>" +
            "<if test='deptId != null'> AND i.dept_id = #{deptId} </if>" +
            "<if test='status != null'> AND i.status = #{status} </if>" +
            "<if test='isUrgent != null'> AND i.is_urgent = #{isUrgent} </if>" +
            "<if test='startTime != null and startTime != \"\"'> AND DATE(i.create_time) &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'> AND DATE(i.create_time) &lt;= #{endTime} </if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (i.title LIKE CONCAT('%',#{keyword},'%') OR i.form_no LIKE CONCAT('%',#{keyword},'%') OR i.applicant_name LIKE CONCAT('%',#{keyword},'%')) </if>" +
            "ORDER BY i.create_time DESC" +
            "</script>")
    Page<FormInstanceVO> selectPageList(Page<FormInstanceVO> page,
                                         @Param("templateId") Long templateId,
                                         @Param("categoryId") Long categoryId,
                                         @Param("formNo") String formNo,
                                         @Param("title") String title,
                                         @Param("applicantId") Long applicantId,
                                         @Param("deptId") Long deptId,
                                         @Param("status") Integer status,
                                         @Param("isUrgent") Integer isUrgent,
                                         @Param("startTime") String startTime,
                                         @Param("endTime") String endTime,
                                         @Param("keyword") String keyword);

    /**
     * 获取表单详情
     */
    @Select("SELECT i.*, t.form_name as template_name, t.form_code as template_code, " +
            "t.category_id, c.category_name, t.form_config, t.form_schema, t.print_template, " +
            "t.flow_id, f.flow_name " +
            "FROM oa_form_instance i " +
            "LEFT JOIN oa_form_template t ON i.template_id = t.id " +
            "LEFT JOIN oa_form_category c ON t.category_id = c.id " +
            "LEFT JOIN oa_approval_flow f ON t.flow_id = f.id " +
            "WHERE i.id = #{id} AND i.deleted = 0")
    FormInstanceVO selectDetailById(@Param("id") Long id);

    /**
     * 生成表单单号
     */
    @Select("SELECT CONCAT('FM', DATE_FORMAT(NOW(), '%Y%m%d'), LPAD(IFNULL(MAX(SUBSTRING(form_no, 11)), 0) + 1, 4, '0')) " +
            "FROM oa_form_instance WHERE form_no LIKE CONCAT('FM', DATE_FORMAT(NOW(), '%Y%m%d'), '%')")
    String generateFormNo();

    /**
     * 更新状态
     */
    @Update("UPDATE oa_form_instance SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 获取待审批表单（通过审批记录ID）
     */
    @Select("SELECT i.*, t.form_name as template_name, t.form_code as template_code " +
            "FROM oa_form_instance i " +
            "LEFT JOIN oa_form_template t ON i.template_id = t.id " +
            "WHERE i.approval_record_id = #{approvalRecordId} AND i.deleted = 0")
    OaFormInstance selectByApprovalRecordId(@Param("approvalRecordId") Long approvalRecordId);

    /**
     * 统计各状态数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM oa_form_instance WHERE deleted = 0 " +
            "<if test='templateId != null'> AND template_id = #{templateId} </if>" +
            "<if test='applicantId != null'> AND applicant_id = #{applicantId} </if>" +
            "<if test='status != null'> AND status = #{status} </if>" +
            "</script>")
    Long countByCondition(@Param("templateId") Long templateId,
                          @Param("applicantId") Long applicantId,
                          @Param("status") Integer status);
}
