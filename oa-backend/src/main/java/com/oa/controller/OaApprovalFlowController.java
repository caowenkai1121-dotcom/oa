package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.ApprovalFlowDTO;
import com.oa.entity.OaApprovalFlow;
import com.oa.entity.OaApprovalNode;
import com.oa.service.OaApprovalFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审批流程控制器
 */
@RestController
@RequestMapping("/approval/flow")
public class OaApprovalFlowController {

    @Autowired
    private OaApprovalFlowService flowService;

    /**
     * 分页查询流程列表
     */
    @GetMapping("/list")
    public Result<Page<OaApprovalFlow>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<OaApprovalFlow> page = new Page<>(pageNum, pageSize);
        return Result.success(flowService.pageList(page, keyword, status));
    }

    /**
     * 获取流程详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        OaApprovalFlow flow = flowService.getFlowDetail(id);
        List<OaApprovalNode> nodes = flowService.getFlowNodes(id);
        Map<String, Object> result = new HashMap<>();
        result.put("flow", flow);
        result.put("nodes", nodes);
        return Result.success(result);
    }

    /**
     * 创建流程
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Validated ApprovalFlowDTO dto) {
        flowService.createFlow(dto);
        return Result.success();
    }

    /**
     * 更新流程
     */
    @PutMapping
    public Result<Void> update(@RequestBody @Validated ApprovalFlowDTO dto) {
        flowService.updateFlow(dto);
        return Result.success();
    }

    /**
     * 删除流程
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        flowService.deleteFlow(id);
        return Result.success();
    }

    /**
     * 启用/禁用流程
     */
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        flowService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 获取流程节点列表
     */
    @GetMapping("/nodes/{flowId}")
    public Result<List<OaApprovalNode>> getNodes(@PathVariable Long flowId) {
        return Result.success(flowService.getFlowNodes(flowId));
    }

    /**
     * 根据业务类型获取流程
     */
    @GetMapping("/businessType/{businessType}")
    public Result<OaApprovalFlow> getByBusinessType(@PathVariable String businessType) {
        return Result.success(flowService.getFlowByBusinessType(businessType));
    }
}
