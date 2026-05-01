package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.entity.OaApprovalType;

import java.util.List;

/**
 * 审批类型服务接口
 */
public interface OaApprovalTypeService extends IService<OaApprovalType> {

    /**
     * 分页查询
     */
    Page<OaApprovalType> pageList(Page<OaApprovalType> page, String keyword, Integer status);

    /**
     * 获取所有启用的类型
     */
    List<OaApprovalType> listEnabled();

    /**
     * 根据类型编码获取类型
     */
    OaApprovalType getByCode(String typeCode);

    /**
     * 创建类型
     */
    void createType(OaApprovalType type);

    /**
     * 更新类型
     */
    void updateType(OaApprovalType type);

    /**
     * 删除类型
     */
    void deleteType(Long id);

    /**
     * 更新状态
     */
    void updateStatus(Long id, Integer status);
}
