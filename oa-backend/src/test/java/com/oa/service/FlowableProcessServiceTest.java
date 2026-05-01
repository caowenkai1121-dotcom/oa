package com.oa.service;

import com.oa.OaApplication;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Flowable流程引擎测试
 */
@SpringBootTest(classes = OaApplication.class)
public class FlowableProcessServiceTest {

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Test
    @DisplayName("测试Flowable服务是否正常注入")
    void testFlowableServicesNotNull() {
        assertNotNull(repositoryService, "RepositoryService should not be null");
        assertNotNull(runtimeService, "RuntimeService should not be null");
        assertNotNull(taskService, "TaskService should not be null");
    }

    @Test
    @DisplayName("测试部署简单流程定义")
    void testDeploySimpleProcess() {
        String bpmnXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<definitions xmlns=\"http://www.omg.org/spec/BPMN/20100524/MODEL\"\n" +
                "             xmlns:flowable=\"http://flowable.org/bpmn\"\n" +
                "             targetNamespace=\"http://oa.test\">\n" +
                "  <process id=\"testProcess\" name=\"测试流程\">\n" +
                "    <startEvent id=\"start\"/>\n" +
                "    <userTask id=\"userTask\" name=\"用户任务\" flowable:assignee=\"1\"/>\n" +
                "    <endEvent id=\"end\"/>\n" +
                "    <sequenceFlow sourceRef=\"start\" targetRef=\"userTask\"/>\n" +
                "    <sequenceFlow sourceRef=\"userTask\" targetRef=\"end\"/>\n" +
                "  </process>\n" +
                "</definitions>";

        org.flowable.engine.repository.Deployment deployment = repositoryService.createDeployment()
                .addString("testProcess.bpmn20.xml", bpmnXml)
                .deploy();

        assertNotNull(deployment, "Deployment should not be null");
        assertNotNull(deployment.getId(), "Deployment ID should not be null");

        // 清理
        repositoryService.deleteDeployment(deployment.getId(), true);
    }

    @Test
    @DisplayName("测试启动流程实例")
    void testStartProcessInstance() {
        // 部署流程
        String bpmnXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<definitions xmlns=\"http://www.omg.org/spec/BPMN/20100524/MODEL\"\n" +
                "             xmlns:flowable=\"http://flowable.org/bpmn\"\n" +
                "             targetNamespace=\"http://oa.test\">\n" +
                "  <process id=\"testStartProcess\" name=\"测试启动流程\">\n" +
                "    <startEvent id=\"start\"/>\n" +
                "    <userTask id=\"userTask\" name=\"用户任务\" flowable:assignee=\"testUser\"/>\n" +
                "    <endEvent id=\"end\"/>\n" +
                "    <sequenceFlow sourceRef=\"start\" targetRef=\"userTask\"/>\n" +
                "    <sequenceFlow sourceRef=\"userTask\" targetRef=\"end\"/>\n" +
                "  </process>\n" +
                "</definitions>";

        org.flowable.engine.repository.Deployment deployment = repositoryService.createDeployment()
                .addString("testStartProcess.bpmn20.xml", bpmnXml)
                .deploy();

        // 启动流程
        Map<String, Object> variables = new HashMap<>();
        variables.put("initiator", "admin");
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                "testStartProcess",
                "business-key-001",
                variables
        );

        assertNotNull(processInstance, "Process instance should not be null");
        assertEquals("business-key-001", processInstance.getBusinessKey(), "Business key should match");

        // 查询任务
        List<Task> tasks = taskService.createTaskQuery()
                .processInstanceId(processInstance.getId())
                .list();
        assertEquals(1, tasks.size(), "Should have one task");
        assertEquals("用户任务", tasks.get(0).getName(), "Task name should match");

        // 清理
        runtimeService.deleteProcessInstance(processInstance.getId(), "Test cleanup");
        repositoryService.deleteDeployment(deployment.getId(), true);
    }

    @Test
    @DisplayName("测试完成用户任务")
    void testCompleteUserTask() {
        // 部署流程
        String bpmnXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<definitions xmlns=\"http://www.omg.org/spec/BPMN/20100524/MODEL\"\n" +
                "             xmlns:flowable=\"http://flowable.org/bpmn\"\n" +
                "             targetNamespace=\"http://oa.test\">\n" +
                "  <process id=\"testCompleteProcess\" name=\"测试完成流程\">\n" +
                "    <startEvent id=\"start\"/>\n" +
                "    <userTask id=\"userTask\" name=\"审批\" flowable:assignee=\"approver\"/>\n" +
                "    <endEvent id=\"end\"/>\n" +
                "    <sequenceFlow sourceRef=\"start\" targetRef=\"userTask\"/>\n" +
                "    <sequenceFlow sourceRef=\"userTask\" targetRef=\"end\"/>\n" +
                "  </process>\n" +
                "</definitions>";

        org.flowable.engine.repository.Deployment deployment = repositoryService.createDeployment()
                .addString("testCompleteProcess.bpmn20.xml", bpmnXml)
                .deploy();

        // 启动流程
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("testCompleteProcess");

        // 查询任务
        Task task = taskService.createTaskQuery()
                .processInstanceId(processInstance.getId())
                .singleResult();

        assertNotNull(task, "Task should exist");

        // 完成任务
        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", true);
        variables.put("comment", "同意");
        taskService.complete(task.getId(), variables);

        // 验证流程结束
        ProcessInstance endedInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(processInstance.getId())
                .singleResult();
        assertNull(endedInstance, "Process instance should be ended");

        // 清理
        repositoryService.deleteDeployment(deployment.getId(), true);
    }
}
