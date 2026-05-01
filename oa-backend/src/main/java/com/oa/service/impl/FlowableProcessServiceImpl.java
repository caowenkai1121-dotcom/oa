package com.oa.service.impl;

import com.oa.service.FlowableProcessService;
import com.oa.vo.ProcessDefinitionVO;
import com.oa.vo.ProcessInstanceVO;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.*;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.impl.cfg.StandaloneProcessEngineConfiguration;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.image.ProcessDiagramGenerator;
import org.flowable.image.impl.DefaultProcessDiagramGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Flowable流程定义服务实现
 */
@Service
public class FlowableProcessServiceImpl implements FlowableProcessService {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private ProcessEngine processEngine;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Deployment deployProcess(String name, String bpmnXml) {
        return repositoryService.createDeployment()
                .name(name)
                .addString(name + ".bpmn20.xml", bpmnXml)
                .deploy();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Deployment deployProcessByFile(String name, MultipartFile file) {
        try {
            String bpmnXml = new String(file.getBytes(), StandardCharsets.UTF_8);
            return deployProcess(name, bpmnXml);
        } catch (IOException e) {
            throw new RuntimeException("读取BPMN文件失败", e);
        }
    }

    @Override
    public List<ProcessDefinitionVO> getProcessDefinitionList(String keyword) {
        List<ProcessDefinition> definitions = repositoryService.createProcessDefinitionQuery()
                .orderByProcessDefinitionVersion().desc()
                .list();

        // 按Key分组，只取最新版本
        Map<String, ProcessDefinition> latestMap = new LinkedHashMap<>();
        for (ProcessDefinition pd : definitions) {
            if (!latestMap.containsKey(pd.getKey())) {
                latestMap.put(pd.getKey(), pd);
            }
        }

        return latestMap.values().stream()
                .filter(pd -> keyword == null || pd.getName().contains(keyword) || pd.getKey().contains(keyword))
                .map(this::convertToProcessDefinitionVO)
                .collect(Collectors.toList());
    }

    @Override
    public String getProcessDefinitionXml(String processDefinitionId) {
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(processDefinitionId)
                .singleResult();

        if (processDefinition == null) {
            return null;
        }

        InputStream inputStream = repositoryService.getResourceAsStream(
                processDefinition.getDeploymentId(),
                processDefinition.getResourceName()
        );

        try {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("读取流程定义XML失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDeployment(String deploymentId, boolean cascade) {
        repositoryService.deleteDeployment(deploymentId, cascade);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void suspendProcessDefinition(String processDefinitionId) {
        repositoryService.suspendProcessDefinitionById(processDefinitionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activateProcessDefinition(String processDefinitionId) {
        repositoryService.activateProcessDefinitionById(processDefinitionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProcessInstance startProcess(String processDefinitionKey, String businessKey, Map<String, Object> variables) {
        return runtimeService.startProcessInstanceByKey(processDefinitionKey, businessKey, variables);
    }

    @Override
    public ProcessInstance getProcessInstance(String processInstanceId) {
        return runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProcessInstance(String processInstanceId, String deleteReason) {
        runtimeService.deleteProcessInstance(processInstanceId, deleteReason);
    }

    @Override
    public List<ProcessInstanceVO> getProcessInstanceList(String businessType) {
        List<ProcessInstance> instances = runtimeService.createProcessInstanceQuery()
                .orderByProcessInstanceId().desc()
                .list();

        return instances.stream()
                .map(this::convertToProcessInstanceVO)
                .collect(Collectors.toList());
    }

    @Override
    public byte[] getProcessDiagram(String processInstanceId) {
        ProcessInstance processInstance = getProcessInstance(processInstanceId);
        if (processInstance == null) {
            // 查询历史流程实例
            HistoricProcessInstance historicInstance = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .singleResult();
            if (historicInstance == null) {
                return null;
            }
        }

        String processDefinitionId = processInstance != null ?
                processInstance.getProcessDefinitionId() :
                historyService.createHistoricProcessInstanceQuery()
                        .processInstanceId(processInstanceId)
                        .singleResult()
                        .getProcessDefinitionId();

        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);

        // 获取当前活动节点
        List<String> activeActivityIds = processInstance != null ?
                runtimeService.getActiveActivityIds(processInstanceId) :
                Collections.emptyList();

        ProcessDiagramGenerator diagramGenerator = processEngine.getProcessEngineConfiguration()
                .getProcessDiagramGenerator();

        try (InputStream inputStream = diagramGenerator.generateDiagram(
                bpmnModel,
                "png",
                activeActivityIds,
                Collections.emptyList(),
                "宋体",
                "宋体",
                "宋体",
                null,
                1.0,
                true
        )) {
            return inputStream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("生成流程图失败", e);
        }
    }

    @Override
    public ProcessInstance getProcessInstanceByBusinessKey(String businessKey) {
        return runtimeService.createProcessInstanceQuery()
                .processInstanceBusinessKey(businessKey)
                .singleResult();
    }

    /**
     * 转换ProcessDefinition为VO
     */
    private ProcessDefinitionVO convertToProcessDefinitionVO(ProcessDefinition pd) {
        ProcessDefinitionVO vo = new ProcessDefinitionVO();
        vo.setId(pd.getId());
        vo.setKey(pd.getKey());
        vo.setName(pd.getName());
        vo.setVersion(pd.getVersion());
        vo.setDeploymentId(pd.getDeploymentId());
        vo.setDescription(pd.getDescription());
        vo.setSuspended(pd.isSuspended());
        vo.setCategory(pd.getCategory());

        // 获取部署时间
        Deployment deployment = repositoryService.createDeploymentQuery()
                .deploymentId(pd.getDeploymentId())
                .singleResult();
        if (deployment != null) {
            vo.setDeploymentTime(deployment.getDeploymentTime());
        }

        return vo;
    }

    /**
     * 转换ProcessInstance为VO
     */
    private ProcessInstanceVO convertToProcessInstanceVO(ProcessInstance pi) {
        ProcessInstanceVO vo = new ProcessInstanceVO();
        vo.setId(pi.getId());
        vo.setProcessDefinitionId(pi.getProcessDefinitionId());
        vo.setProcessDefinitionKey(pi.getProcessDefinitionKey());
        vo.setProcessDefinitionName(pi.getProcessDefinitionName());
        vo.setBusinessKey(pi.getBusinessKey());
        vo.setStartTime(pi.getStartTime());

        // 获取流程变量
        Map<String, Object> variables = runtimeService.getVariables(pi.getId());
        vo.setVariables(variables);

        if (variables.get("startUserId") != null) {
            vo.setStartUserId(Long.valueOf(variables.get("startUserId").toString()));
        }
        if (variables.get("startUserName") != null) {
            vo.setStartUserName(variables.get("startUserName").toString());
        }
        if (variables.get("businessType") != null) {
            vo.setBusinessType(variables.get("businessType").toString());
        }
        if (variables.get("title") != null) {
            vo.setTitle(variables.get("title").toString());
        }

        vo.setStatus(0); // 进行中
        vo.setStatusText("进行中");

        return vo;
    }
}
