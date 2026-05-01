package com.oa.service.form;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.form.FormTemplateDTO;
import com.oa.entity.form.OaFormTemplate;
import com.oa.vo.form.FormTemplateVO;

import java.util.List;

/**
 * 表单模板服务接口
 */
public interface OaFormTemplateService extends IService<OaFormTemplate> {

    /**
     * 分页查询模板列表
     */
    Page<FormTemplateVO> pageList(Integer pageNum, Integer pageSize, Long categoryId, String keyword, Integer status, Integer formType);

    /**
     * 获取模板详情
     */
    FormTemplateVO getDetail(Long id);

    /**
     * 创建模板
     */
    void createTemplate(FormTemplateDTO dto);

    /**
     * 更新模板
     */
    void updateTemplate(FormTemplateDTO dto);

    /**
     * 删除模板
     */
    void deleteTemplate(Long id);

    /**
     * 发布模板
     */
    void publishTemplate(Long id);

    /**
     * 停用模板
     */
    void disableTemplate(Long id);

    /**
     * 复制模板
     */
    Long copyTemplate(Long id);

    /**
     * 获取用户可发起的表单列表
     */
    List<OaFormTemplate> getCanSubmitForms(Long userId, Long deptId, Long roleId, Boolean isAdmin);

    /**
     * 根据分类获取模板列表
     */
    List<OaFormTemplate> getByCategoryId(Long categoryId);

    /**
     * 检查编码是否存在
     */
    boolean checkFormCode(String formCode, Long excludeId);
}
