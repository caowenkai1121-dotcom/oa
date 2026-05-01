package com.oa.controller.form;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.form.FormTemplateDTO;
import com.oa.entity.form.OaFormTemplate;
import com.oa.security.LoginUser;
import com.oa.service.form.OaFormTemplateService;
import com.oa.utils.RequestUtils;
import com.oa.vo.form.FormTemplateVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 表单模板控制器
 */
@RestController
@RequestMapping("/form/template")
public class OaFormTemplateController {

    @Autowired
    private OaFormTemplateService templateService;

    /**
     * 分页查询模板列表
     */
    @GetMapping("/page")
    public Result<Page<FormTemplateVO>> pageList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer formType) {
        return Result.success(templateService.pageList(pageNum, pageSize, categoryId, keyword, status, formType));
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/{id}")
    public Result<FormTemplateVO> getDetail(@PathVariable Long id) {
        return Result.success(templateService.getDetail(id));
    }

    /**
     * 创建模板
     */
    @PostMapping
    public Result<Void> createTemplate(@RequestBody @Valid FormTemplateDTO dto) {
        templateService.createTemplate(dto);
        return Result.success();
    }

    /**
     * 更新模板
     */
    @PutMapping
    public Result<Void> updateTemplate(@RequestBody @Valid FormTemplateDTO dto) {
        templateService.updateTemplate(dto);
        return Result.success();
    }

    /**
     * 删除模板
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        templateService.deleteTemplate(id);
        return Result.success();
    }

    /**
     * 发布模板
     */
    @PutMapping("/{id}/publish")
    public Result<Void> publishTemplate(@PathVariable Long id) {
        templateService.publishTemplate(id);
        return Result.success();
    }

    /**
     * 停用模板
     */
    @PutMapping("/{id}/disable")
    public Result<Void> disableTemplate(@PathVariable Long id) {
        templateService.disableTemplate(id);
        return Result.success();
    }

    /**
     * 复制模板
     */
    @PostMapping("/{id}/copy")
    public Result<Map<String, Long>> copyTemplate(@PathVariable Long id) {
        Long newId = templateService.copyTemplate(id);
        Map<String, Long> result = new HashMap<>();
        result.put("id", newId);
        return Result.success(result);
    }

    /**
     * 获取用户可发起的表单列表
     */
    @GetMapping("/can-submit")
    public Result<List<OaFormTemplate>> getCanSubmitForms() {
        LoginUser loginUser = RequestUtils.getLoginUser();
        // 管理员（userType=3）可以查看所有已发布的表单
        boolean isAdmin = loginUser.getUserType() != null && loginUser.getUserType() == 3;
        List<OaFormTemplate> forms = templateService.getCanSubmitForms(
                loginUser.getUserId(),
                loginUser.getDeptId(),
                null,
                isAdmin
        );
        return Result.success(forms);
    }

    /**
     * 根据分类获取模板列表
     */
    @GetMapping("/by-category/{categoryId}")
    public Result<List<OaFormTemplate>> getByCategoryId(@PathVariable Long categoryId) {
        return Result.success(templateService.getByCategoryId(categoryId));
    }

    /**
     * 检查编码是否存在
     */
    @GetMapping("/check-code")
    public Result<Boolean> checkFormCode(
            @RequestParam String formCode,
            @RequestParam(required = false) Long excludeId) {
        return Result.success(templateService.checkFormCode(formCode, excludeId));
    }
}
