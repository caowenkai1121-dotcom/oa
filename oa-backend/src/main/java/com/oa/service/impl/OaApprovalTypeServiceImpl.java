package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.OaApprovalType;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaApprovalTypeMapper;
import com.oa.service.OaApprovalTypeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 审批类型服务实现
 */
@Service
public class OaApprovalTypeServiceImpl extends ServiceImpl<OaApprovalTypeMapper, OaApprovalType>
        implements OaApprovalTypeService {

    @Override
    public Page<OaApprovalType> pageList(Page<OaApprovalType> page, String keyword, Integer status) {
        LambdaQueryWrapper<OaApprovalType> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(OaApprovalType::getTypeName, keyword);
        }
        if (status != null) {
            wrapper.eq(OaApprovalType::getStatus, status);
        }
        wrapper.orderByAsc(OaApprovalType::getSort);
        return page(page, wrapper);
    }

    @Override
    public List<OaApprovalType> listEnabled() {
        return list(new LambdaQueryWrapper<OaApprovalType>()
                .eq(OaApprovalType::getStatus, 1)
                .orderByAsc(OaApprovalType::getSort));
    }

    @Override
    public OaApprovalType getByCode(String typeCode) {
        return getOne(new LambdaQueryWrapper<OaApprovalType>()
                .eq(OaApprovalType::getTypeCode, typeCode)
                .eq(OaApprovalType::getStatus, 1));
    }

    @Override
    public void createType(OaApprovalType type) {
        // 检查编码是否重复
        OaApprovalType existing = getOne(new LambdaQueryWrapper<OaApprovalType>()
                .eq(OaApprovalType::getTypeCode, type.getTypeCode()));
        if (existing != null) {
            throw new BusinessException("类型编码已存在");
        }
        save(type);
    }

    @Override
    public void updateType(OaApprovalType type) {
        OaApprovalType existing = getById(type.getId());
        if (existing == null) {
            throw new BusinessException("类型不存在");
        }
        // 检查编码是否重复
        if (!existing.getTypeCode().equals(type.getTypeCode())) {
            OaApprovalType other = getOne(new LambdaQueryWrapper<OaApprovalType>()
                    .eq(OaApprovalType::getTypeCode, type.getTypeCode()));
            if (other != null) {
                throw new BusinessException("类型编码已存在");
            }
        }
        updateById(type);
    }

    @Override
    public void deleteType(Long id) {
        removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        OaApprovalType type = getById(id);
        if (type == null) {
            throw new BusinessException("类型不存在");
        }
        type.setStatus(status);
        updateById(type);
    }
}
