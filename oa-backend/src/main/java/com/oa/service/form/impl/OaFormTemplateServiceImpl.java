package com.oa.service.form.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.dto.form.FormPermissionDTO;
import com.oa.dto.form.FormTemplateDTO;
import com.oa.entity.form.OaFormPermission;
import com.oa.entity.form.OaFormTemplate;
import com.oa.entity.form.OaFormVersion;
import com.oa.exception.BusinessException;
import com.oa.mapper.form.OaFormPermissionMapper;
import com.oa.mapper.form.OaFormTemplateMapper;
import com.oa.mapper.form.OaFormVersionMapper;
import com.oa.security.LoginUser;
import com.oa.service.form.OaFormTemplateService;
import com.oa.utils.RequestUtils;
import com.oa.vo.form.FormTemplateVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 表单模板服务实现
 */
@Service
public class OaFormTemplateServiceImpl extends ServiceImpl<OaFormTemplateMapper, OaFormTemplate> implements OaFormTemplateService {

    @Autowired
    private OaFormPermissionMapper permissionMapper;

    @Autowired
    private OaFormVersionMapper versionMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public Page<FormTemplateVO> pageList(Integer pageNum, Integer pageSize, Long categoryId, String keyword, Integer status, Integer formType) {
        Page<FormTemplateVO> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectPageList(page, categoryId, keyword, status, formType);
    }

    @Override
    public FormTemplateVO getDetail(Long id) {
        FormTemplateVO vo = baseMapper.selectDetailById(id);
        if (vo != null) {
            // 获取权限配置
            List<OaFormPermission> permissions = permissionMapper.selectByTemplateId(id);
            vo.setFormConfig(vo.getFormConfig()); // 前端直接使用
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTemplate(FormTemplateDTO dto) {
        // 检查编码唯一性
        if (dto.getFormCode() != null && checkFormCode(dto.getFormCode(), null)) {
            throw new BusinessException("表单编码已存在");
        }

        OaFormTemplate template = new OaFormTemplate();
        BeanUtils.copyProperties(dto, template);
        template.setStatus(0); // 草稿状态
        template.setVersion(1);
        template.setIsSystem(0);
        template.setFormType(dto.getFormType() != null ? dto.getFormType() : 1);
        template.setCreateBy(RequestUtils.getCurrentUserId());
        save(template);

        // 保存权限配置
        savePermissions(template.getId(), dto.getPermissionConfig());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(FormTemplateDTO dto) {
        OaFormTemplate template = getById(dto.getId());
        if (template == null) {
            throw new BusinessException("模板不存在");
        }

        // 检查编码唯一性
        if (dto.getFormCode() != null && checkFormCode(dto.getFormCode(), dto.getId())) {
            throw new BusinessException("表单编码已存在");
        }

        BeanUtils.copyProperties(dto, template);
        updateById(template);

        // 更新权限配置
        savePermissions(template.getId(), dto.getPermissionConfig());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        OaFormTemplate template = getById(id);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }
        if (template.getIsSystem() == 1) {
            throw new BusinessException("系统表单不能删除");
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishTemplate(Long id) {
        OaFormTemplate template = getById(id);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }

        // 保存版本记录
        OaFormVersion version = new OaFormVersion();
        version.setTemplateId(id);
        version.setVersion(template.getVersion());
        version.setFormConfig(template.getFormConfig());
        version.setFormSchema(template.getFormSchema());
        version.setPrintTemplate(template.getPrintTemplate());
        version.setPublishBy(RequestUtils.getCurrentUserId());
        version.setStatus(1);
        versionMapper.insert(version);

        // 更新模板状态
        template.setStatus(1);
        template.setVersion(template.getVersion() + 1);
        updateById(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableTemplate(Long id) {
        OaFormTemplate template = getById(id);
        if (template == null) {
            throw new BusinessException("模板不存在");
        }
        template.setStatus(2);
        updateById(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyTemplate(Long id) {
        OaFormTemplate source = getById(id);
        if (source == null) {
            throw new BusinessException("源模板不存在");
        }

        OaFormTemplate target = new OaFormTemplate();
        BeanUtils.copyProperties(source, target);
        target.setId(null);
        target.setFormName(source.getFormName() + "(副本)");
        target.setFormCode(source.getFormCode() != null ? source.getFormCode() + "_copy" : null);
        target.setStatus(0);
        target.setVersion(1);
        target.setIsSystem(0);
        target.setCreateBy(RequestUtils.getCurrentUserId());
        save(target);

        // 复制权限配置
        List<OaFormPermission> permissions = permissionMapper.selectByTemplateId(id);
        for (OaFormPermission p : permissions) {
            OaFormPermission newP = new OaFormPermission();
            BeanUtils.copyProperties(p, newP);
            newP.setId(null);
            newP.setTemplateId(target.getId());
            permissionMapper.insert(newP);
        }

        return target.getId();
    }

    @Override
    public List<OaFormTemplate> getCanSubmitForms(Long userId, Long deptId, Long roleId, Boolean isAdmin) {
        return baseMapper.selectCanSubmit(userId, deptId, roleId, isAdmin);
    }

    @Override
    public List<OaFormTemplate> getByCategoryId(Long categoryId) {
        return baseMapper.selectByCategoryId(categoryId);
    }

    @Override
    public boolean checkFormCode(String formCode, Long excludeId) {
        return baseMapper.countByFormCode(formCode, excludeId) > 0;
    }

    /**
     * 保存权限配置
     */
    private void savePermissions(Long templateId, String permissionConfig) {
        if (permissionConfig == null || permissionConfig.isEmpty()) {
            return;
        }

        try {
            FormPermissionDTO dto = objectMapper.readValue(permissionConfig, FormPermissionDTO.class);

            // 删除旧权限
            permissionMapper.deleteByTemplateId(templateId);

            List<OaFormPermission> permissions = new ArrayList<>();

            // 保存可发起权限
            if (dto.getCanSubmit() != null) {
                permissions.addAll(buildPermissions(templateId, 1, dto.getCanSubmit()));
            }

            // 保存可管理权限
            if (dto.getCanManage() != null) {
                permissions.addAll(buildPermissions(templateId, 2, dto.getCanManage()));
            }

            // 保存可查看权限
            if (dto.getCanView() != null) {
                permissions.addAll(buildPermissions(templateId, 3, dto.getCanView()));
            }

            // 批量插入
            for (OaFormPermission p : permissions) {
                permissionMapper.insert(p);
            }
        } catch (JsonProcessingException e) {
            throw new BusinessException("权限配置格式错误");
        }
    }

    /**
     * 构建权限列表
     */
    private List<OaFormPermission> buildPermissions(Long templateId, int permissionType, FormPermissionDTO.PermissionConfig config) {
        List<OaFormPermission> permissions = new ArrayList<>();
        Long userId = RequestUtils.getCurrentUserId();

        // 全员
        if (config.getAllUser() != null && config.getAllUser()) {
            OaFormPermission p = new OaFormPermission();
            p.setTemplateId(templateId);
            p.setPermissionType(permissionType);
            p.setTargetType(1);
            p.setCreateBy(userId);
            permissions.add(p);
            return permissions;
        }

        // 部门
        if (config.getDeptIds() != null) {
            for (Long deptId : config.getDeptIds()) {
                OaFormPermission p = new OaFormPermission();
                p.setTemplateId(templateId);
                p.setPermissionType(permissionType);
                p.setTargetType(2);
                p.setTargetId(deptId);
                p.setCreateBy(userId);
                permissions.add(p);
            }
        }

        // 角色
        if (config.getRoleIds() != null) {
            for (Long roleId : config.getRoleIds()) {
                OaFormPermission p = new OaFormPermission();
                p.setTemplateId(templateId);
                p.setPermissionType(permissionType);
                p.setTargetType(3);
                p.setTargetId(roleId);
                p.setCreateBy(userId);
                permissions.add(p);
            }
        }

        // 用户
        if (config.getUserIds() != null) {
            for (Long uid : config.getUserIds()) {
                OaFormPermission p = new OaFormPermission();
                p.setTemplateId(templateId);
                p.setPermissionType(permissionType);
                p.setTargetType(4);
                p.setTargetId(uid);
                p.setCreateBy(userId);
                permissions.add(p);
            }
        }

        return permissions;
    }
}
