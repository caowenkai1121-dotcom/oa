package com.oa.service;

import com.oa.dto.ProcessModelDTO;
import com.oa.vo.ProcessDefinitionVO;
import com.oa.vo.ProcessInstanceVO;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Flowable流程定义服务
 */
public interface FlowableProcessService {

    /**
     * 部署流程定义（通过BPMN XML文件）
     * @param name 流程名称
     * @param bpmnXml BPMN XML内容
     * @return 部署结果
     */
    Deployment deployProcess(String name, String bpmnXml);

    /**
     * 部署流程定义（通过上传文件）
     * @param name 流程名称
     * @param file BPMN文件
     * @return 部署结果
     */
    Deployment deployProcessByFile(String name, MultipartFile file);

    /**
     * 获取流程定义列表
     * @param keyword 关键词
     * @return 流程定义列表
     */
    List<ProcessDefinitionVO> getProcessDefinitionList(String keyword);

    /**
     * 获取流程定义XML
     * @param processDefinitionId 流程定义ID
     * @return XML内容
     */
    String getProcessDefinitionXml(String processDefinitionId);

    /**
     * 删除流程定义
     * @param deploymentId 部署ID
     * @param cascade 是否级联删除
     */
    void deleteDeployment(String deploymentId, boolean cascade);

    /**
     * 挂起流程定义
     * @param processDefinitionId 流程定义ID
     */
    void suspendProcessDefinition(String processDefinitionId);

    /**
     * 激活流程定义
     * @param processDefinitionId 流程定义ID
     */
    void activateProcessDefinition(String processDefinitionId);

    /**
     * 启动流程实例
     * @param processDefinitionKey 流程定义Key
     * @param businessKey 业务Key
     * @param variables 流程变量
     * @return 流程实例
     */
    ProcessInstance startProcess(String processDefinitionKey, String businessKey, Map<String, Object> variables);

    /**
     * 获取流程实例
     * @param processInstanceId 流程实例ID
     * @return 流程实例
     */
    ProcessInstance getProcessInstance(String processInstanceId);

    /**
     * 删除流程实例
     * @param processInstanceId 流程实例ID
     * @param deleteReason 删除原因
     */
    void deleteProcessInstance(String processInstanceId, String deleteReason);

    /**
     * 获取流程实例列表
     * @param businessType 业务类型
     * @return 流程实例列表
     */
    List<ProcessInstanceVO> getProcessInstanceList(String businessType);

    /**
     * 获取流程图（高亮当前节点）
     * @param processInstanceId 流程实例ID
     * @return 图片字节
     */
    byte[] getProcessDiagram(String processInstanceId);

    /**
     * 根据业务Key获取流程实例
     * @param businessKey 业务Key
     * @return 流程实例
     */
    ProcessInstance getProcessInstanceByBusinessKey(String businessKey);
}
