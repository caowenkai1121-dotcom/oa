package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.ApprovalActionDTO;
import com.oa.vo.ApprovalDetailVO;
import com.oa.vo.ApprovalTaskVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 审批任务服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaApprovalTaskServiceTest {

    @Autowired
    private OaApprovalTaskService taskService;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试获取待办列表")
    void testGetTodoList() {
        Page<ApprovalTaskVO> page = new Page<>(1, 10);

        IPage<ApprovalTaskVO> result = taskService.getTodoList(page, ADMIN_USER_ID, null);

        assertNotNull(result, "Result should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(result.getRecords(), "Records should not be null");
    }

    @Test
    @DisplayName("测试获取已办列表")
    void testGetDoneList() {
        Page<ApprovalTaskVO> page = new Page<>(1, 10);

        IPage<ApprovalTaskVO> result = taskService.getDoneList(page, ADMIN_USER_ID, null);

        assertNotNull(result, "Result should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试获取我发起的列表")
    void testGetMineList() {
        Page<ApprovalTaskVO> page = new Page<>(1, 10);

        IPage<ApprovalTaskVO> result = taskService.getMineList(page, ADMIN_USER_ID, null, null);

        assertNotNull(result, "Result should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试获取抄送我的列表")
    void testGetCcList() {
        Page<ApprovalTaskVO> page = new Page<>(1, 10);

        IPage<ApprovalTaskVO> result = taskService.getCcList(page, ADMIN_USER_ID);

        assertNotNull(result, "Result should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
    }

    @Test
    @DisplayName("测试执行审批操作 - 无效任务ID")
    void testExecuteActionWithInvalidTaskId() {
        ApprovalActionDTO dto = new ApprovalActionDTO();
        dto.setTaskId(-1L);
        dto.setAction(1);
        dto.setOpinion("测试审批");

        // 应该抛出异常或返回错误
        assertThrows(Exception.class, () -> {
            taskService.executeAction(dto, ADMIN_USER_ID);
        }, "Should throw exception for invalid task ID");
    }
}
