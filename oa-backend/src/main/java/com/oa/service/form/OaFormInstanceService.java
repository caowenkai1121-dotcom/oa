package com.oa.service.form;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.dto.form.FormInstanceDTO;
import com.oa.dto.form.FormQueryDTO;
import com.oa.entity.form.OaFormInstance;
import com.oa.vo.form.FormDetailVO;
import com.oa.vo.form.FormInstanceVO;

import java.util.List;

/**
 * 表单实例服务接口
 */
public interface OaFormInstanceService extends IService<OaFormInstance> {

    /**
     * 分页查询表单实例
     */
    Page<FormInstanceVO> pageList(FormQueryDTO query);

    /**
     * 获取表单详情
     */
    FormDetailVO getDetail(Long id);

    /**
     * 创建表单实例（保存草稿）
     */
    Long saveDraft(FormInstanceDTO dto);

    /**
     * 提交表单
     */
    Long submitForm(FormInstanceDTO dto);

    /**
     * 更新表单实例
     */
    void updateInstance(FormInstanceDTO dto);

    /**
     * 删除表单实例
     */
    void deleteInstance(Long id);

    /**
     * 撤回表单
     */
    void withdrawForm(Long id);

    /**
     * 我发起的表单
     */
    Page<FormInstanceVO> getMyForms(FormQueryDTO query);

    /**
     * 待我审批的表单
     */
    Page<FormInstanceVO> getTodoForms(FormQueryDTO query);

    /**
     * 抄送我的表单
     */
    Page<FormInstanceVO> getCcForms(FormQueryDTO query);

    /**
     * 审批通过回调
     */
    void onApprovalPassed(Long instanceId);

    /**
     * 审批拒绝回调
     */
    void onApprovalRejected(Long instanceId, String reason);

    /**
     * 审批中回调
     */
    void onApprovalProcessing(Long instanceId);

    /**
     * 根据审批记录ID获取表单实例
     */
    OaFormInstance getByApprovalRecordId(Long approvalRecordId);

    /**
     * 导出表单数据
     */
    byte[] exportFormData(List<Long> ids);

    /**
     * 打印表单
     */
    String getPrintContent(Long id);
}
