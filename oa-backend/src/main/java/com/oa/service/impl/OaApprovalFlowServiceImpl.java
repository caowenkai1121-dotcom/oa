package com.oa.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.ApprovalFlowDTO;
import com.oa.entity.OaApprovalFlow;
import com.oa.entity.OaApprovalNode;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaApprovalFlowMapper;
import com.oa.mapper.OaApprovalNodeMapper;
import com.oa.service.OaApprovalFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 审批流程服务实现
 */
@Service
public class OaApprovalFlowServiceImpl extends ServiceImpl<OaApprovalFlowMapper, OaApprovalFlow>
        implements OaApprovalFlowService {

    @Autowired
    private OaApprovalNodeMapper nodeMapper;

    @Override
    public Page<OaApprovalFlow> pageList(Page<OaApprovalFlow> page, String keyword, Integer status) {
        LambdaQueryWrapper<OaApprovalFlow> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(OaApprovalFlow::getFlowName, keyword);
        }
        if (status != null) {
            wrapper.eq(OaApprovalFlow::getStatus, status);
        }
        wrapper.orderByDesc(OaApprovalFlow::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createFlow(ApprovalFlowDTO dto) {
        // 保存流程
        OaApprovalFlow flow = new OaApprovalFlow();
        flow.setFlowName(dto.getFlowName());
        flow.setTypeId(dto.getTypeId());
        flow.setDescription(dto.getDescription());
        flow.setFormConfig(dto.getFormConfig());
        flow.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        flow.setVersion(1);

        // 更新 flowConfig 中的审批人信息
        if (StringUtils.hasText(dto.getFlowConfig()) && dto.getNodes() != null) {
            try {
                com.alibaba.fastjson2.JSONObject graphData = JSON.parseObject(dto.getFlowConfig());
                com.alibaba.fastjson2.JSONArray nodesArray = graphData.getJSONArray("nodes");
                if (nodesArray != null) {
                    for (int i = 0; i < nodesArray.size(); i++) {
                        com.alibaba.fastjson2.JSONObject nodeObj = nodesArray.getJSONObject(i);
                        String nodeId = nodeObj.getString("id");
                        // 查找对应的节点配置
                        for (ApprovalFlowDTO.NodeConfig nc : dto.getNodes()) {
                            if (nodeId != null && nodeId.equals(nc.getId())) {
                                com.alibaba.fastjson2.JSONObject props = nodeObj.getJSONObject("properties");
                                if (props == null) {
                                    props = new com.alibaba.fastjson2.JSONObject();
                                    nodeObj.put("properties", props);
                                }
                                if (nc.getApproverIds() != null) {
                                    props.put("approverIds", nc.getApproverIds());
                                }
                                if (nc.getApproverType() != null) {
                                    props.put("approverType", nc.getApproverType());
                                }
                                if (nc.getNodeMode() != null) {
                                    props.put("nodeMode", nc.getNodeMode());
                                }
                                if (nc.getConditionExpr() != null) {
                                    props.put("conditionExpr", nc.getConditionExpr());
                                }
                                if (nc.getJoinType() != null) {
                                    props.put("joinType", nc.getJoinType());
                                }
                                break;
                            }
                        }
                    }
                }
                flow.setFlowConfig(graphData.toJSONString());
            } catch (Exception e) {
                flow.setFlowConfig(dto.getFlowConfig());
            }
        } else if (StringUtils.hasText(dto.getFlowConfig())) {
            flow.setFlowConfig(dto.getFlowConfig());
        }

        save(flow);

        // 保存节点
        if (dto.getNodes() != null && !dto.getNodes().isEmpty()) {
            int sort = 1;
            for (ApprovalFlowDTO.NodeConfig nodeConfig : dto.getNodes()) {
                OaApprovalNode node = new OaApprovalNode();
                node.setFlowId(flow.getId());
                node.setNodeId(nodeConfig.getId()); // 保存前端节点ID
                node.setNodeName(nodeConfig.getName());
                node.setNodeType(nodeConfig.getNodeType() != null ? nodeConfig.getNodeType() : 1);
                node.setNodeMode(nodeConfig.getNodeMode() != null ? nodeConfig.getNodeMode() : 1);
                node.setPassCondition(StringUtils.hasText(nodeConfig.getPassCondition()) ?
                        nodeConfig.getPassCondition() : "ALL");
                node.setPassPercent(nodeConfig.getPassPercent() != null ? nodeConfig.getPassPercent() : 100);
                node.setApproverType(nodeConfig.getApproverType());
                if (nodeConfig.getApproverIds() != null && !nodeConfig.getApproverIds().isEmpty()) {
                    node.setApproverIds(JSON.toJSONString(nodeConfig.getApproverIds()));
                }
                node.setConditionExpr(nodeConfig.getConditionExpr());
                node.setJoinType(nodeConfig.getJoinType() != null ? nodeConfig.getJoinType() : 1);
                node.setSort(sort++);
                node.setTimeoutHours(nodeConfig.getTimeoutHours() != null ? nodeConfig.getTimeoutHours() : 0);
                node.setTimeoutAction(nodeConfig.getTimeoutAction() != null ? nodeConfig.getTimeoutAction() : 0);
                node.setAutoApprove(nodeConfig.getAutoApprove() != null ? nodeConfig.getAutoApprove() : 0);
                nodeMapper.insert(node);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFlow(ApprovalFlowDTO dto) {
        OaApprovalFlow flow = getById(dto.getId());
        if (flow == null) {
            throw new BusinessException("流程不存在");
        }

        flow.setFlowName(dto.getFlowName());
        flow.setDescription(dto.getDescription());
        flow.setFormConfig(dto.getFormConfig());
        if (dto.getStatus() != null) {
            flow.setStatus(dto.getStatus());
        }
        flow.setVersion(flow.getVersion() + 1);

        // 删除旧节点
        nodeMapper.delete(new LambdaQueryWrapper<OaApprovalNode>()
                .eq(OaApprovalNode::getFlowId, flow.getId()));

        // 保存新节点
        if (dto.getNodes() != null && !dto.getNodes().isEmpty()) {
            int sort = 1;
            for (ApprovalFlowDTO.NodeConfig nodeConfig : dto.getNodes()) {
                OaApprovalNode node = new OaApprovalNode();
                node.setFlowId(flow.getId());
                node.setNodeId(nodeConfig.getId()); // 保存前端节点ID
                node.setNodeName(nodeConfig.getName());
                node.setNodeType(nodeConfig.getNodeType() != null ? nodeConfig.getNodeType() : 1);
                node.setNodeMode(nodeConfig.getNodeMode() != null ? nodeConfig.getNodeMode() : 1);
                node.setPassCondition(StringUtils.hasText(nodeConfig.getPassCondition()) ?
                        nodeConfig.getPassCondition() : "ALL");
                node.setPassPercent(nodeConfig.getPassPercent() != null ? nodeConfig.getPassPercent() : 100);
                node.setApproverType(nodeConfig.getApproverType());
                if (nodeConfig.getApproverIds() != null && !nodeConfig.getApproverIds().isEmpty()) {
                    node.setApproverIds(JSON.toJSONString(nodeConfig.getApproverIds()));
                }
                node.setConditionExpr(nodeConfig.getConditionExpr());
                node.setJoinType(nodeConfig.getJoinType() != null ? nodeConfig.getJoinType() : 1);
                node.setSort(sort++);
                node.setTimeoutHours(nodeConfig.getTimeoutHours() != null ? nodeConfig.getTimeoutHours() : 0);
                node.setTimeoutAction(nodeConfig.getTimeoutAction() != null ? nodeConfig.getTimeoutAction() : 0);
                node.setAutoApprove(nodeConfig.getAutoApprove() != null ? nodeConfig.getAutoApprove() : 0);
                nodeMapper.insert(node);
            }
        }

        // 更新 flowConfig 中的审批人信息，确保与节点表同步
        if (StringUtils.hasText(dto.getFlowConfig()) && dto.getNodes() != null) {
            try {
                com.alibaba.fastjson2.JSONObject graphData = JSON.parseObject(dto.getFlowConfig());
                com.alibaba.fastjson2.JSONArray nodesArray = graphData.getJSONArray("nodes");
                if (nodesArray != null) {
                    for (int i = 0; i < nodesArray.size(); i++) {
                        com.alibaba.fastjson2.JSONObject nodeObj = nodesArray.getJSONObject(i);
                        String nodeId = nodeObj.getString("id");
                        // 查找对应的节点配置
                        for (ApprovalFlowDTO.NodeConfig nc : dto.getNodes()) {
                            if (nodeId != null && nodeId.equals(nc.getId())) {
                                com.alibaba.fastjson2.JSONObject props = nodeObj.getJSONObject("properties");
                                if (props == null) {
                                    props = new com.alibaba.fastjson2.JSONObject();
                                    nodeObj.put("properties", props);
                                }
                                if (nc.getApproverIds() != null) {
                                    props.put("approverIds", nc.getApproverIds());
                                }
                                if (nc.getApproverType() != null) {
                                    props.put("approverType", nc.getApproverType());
                                }
                                if (nc.getNodeMode() != null) {
                                    props.put("nodeMode", nc.getNodeMode());
                                }
                                if (nc.getConditionExpr() != null) {
                                    props.put("conditionExpr", nc.getConditionExpr());
                                }
                                if (nc.getJoinType() != null) {
                                    props.put("joinType", nc.getJoinType());
                                }
                                break;
                            }
                        }
                    }
                }
                flow.setFlowConfig(graphData.toJSONString());
            } catch (Exception e) {
                // 解析失败，使用原始 flowConfig
                flow.setFlowConfig(dto.getFlowConfig());
            }
        } else if (StringUtils.hasText(dto.getFlowConfig())) {
            flow.setFlowConfig(dto.getFlowConfig());
        }

        updateById(flow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFlow(Long id) {
        OaApprovalFlow flow = getById(id);
        if (flow == null) {
            throw new BusinessException("流程不存在");
        }
        removeById(id);
        // 删除节点
        nodeMapper.delete(new LambdaQueryWrapper<OaApprovalNode>()
                .eq(OaApprovalNode::getFlowId, id));
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        OaApprovalFlow flow = getById(id);
        if (flow == null) {
            throw new BusinessException("流程不存在");
        }
        flow.setStatus(status);
        updateById(flow);
    }

    @Override
    public OaApprovalFlow getFlowDetail(Long id) {
        return getById(id);
    }

    @Override
    public List<OaApprovalNode> getFlowNodes(Long flowId) {
        return nodeMapper.selectByFlowId(flowId);
    }

    @Override
    public OaApprovalFlow getFlowByBusinessType(String businessType) {
        return baseMapper.selectByBusinessType(businessType);
    }
}
