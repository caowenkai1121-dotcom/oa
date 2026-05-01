package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.HrResignApplyDTO;
import com.oa.entity.OaHrHandoverItem;
import com.oa.entity.OaHrResignApply;
import com.oa.mapper.OaHrResignApplyMapper;
import com.oa.vo.HrResignApplyVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 离职申请服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaHrResignApplyServiceTest {

    @Autowired
    private OaHrResignApplyService resignApplyService;

    @Autowired
    private OaHrResignApplyMapper resignApplyMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试提交离职申请-主动离职")
    void testSubmitApply_VoluntaryResign() {
        HrResignApplyDTO dto = new HrResignApplyDTO();
        dto.setResignType(1); // 主动离职
        dto.setResignReason("个人发展原因，决定离职");
        dto.setExpectedLeaveDate(LocalDate.now().plusDays(30));
        dto.setWorkHandover("工作交接：项目A已完成，文档已整理");
        dto.setSubmitNow(false);

        Long id = resignApplyService.submitApply(dto, ADMIN_USER_ID);

        assertNotNull(id, "ID should be generated");

        // 验证记录已创建
        OaHrResignApply saved = resignApplyMapper.selectById(id);
        assertNotNull(saved, "Resign apply should be saved");
        assertEquals(1, saved.getResignType(), "Resign type should match");
        assertEquals("个人发展原因，决定离职", saved.getResignReason(), "Reason should match");
        assertEquals(0, saved.getStatus(), "Status should be draft");
        assertEquals(0, saved.getHandoverStatus(), "Handover status should be not started");
    }

    @Test
    @DisplayName("测试提交离职申请-带交接清单")
    void testSubmitApply_WithHandoverItems() {
        HrResignApplyDTO dto = new HrResignApplyDTO();
        dto.setResignType(1);
        dto.setResignReason("测试带交接清单的离职申请");
        dto.setExpectedLeaveDate(LocalDate.now().plusDays(30));
        dto.setWorkHandover("工作交接说明");

        // 添加交接清单
        List<HrResignApplyDTO.HandoverItemDTO> handoverItems = new ArrayList<>();

        HrResignApplyDTO.HandoverItemDTO item1 = new HrResignApplyDTO.HandoverItemDTO();
        item1.setItemType(1); // 工作事项
        item1.setItemName("项目A交接");
        item1.setItemContent("完成项目A的所有代码和文档交接");
        handoverItems.add(item1);

        HrResignApplyDTO.HandoverItemDTO item2 = new HrResignApplyDTO.HandoverItemDTO();
        item2.setItemType(2); // 文档资料
        item2.setItemName("技术文档交接");
        item2.setItemContent("技术文档整理完成");
        handoverItems.add(item2);

        dto.setHandoverItems(handoverItems);
        dto.setSubmitNow(false);

        Long id = resignApplyService.submitApply(dto, ADMIN_USER_ID);

        assertNotNull(id, "ID should be generated");

        // 验证记录已创建
        OaHrResignApply saved = resignApplyMapper.selectById(id);
        assertNotNull(saved, "Resign apply should be saved");

        // 验证详情中包含交接清单
        HrResignApplyVO detail = resignApplyService.getDetail(id);
        assertNotNull(detail.getHandoverItems(), "Handover items should not be null");
        assertEquals(2, detail.getHandoverItems().size(), "Should have 2 handover items");
    }

    @Test
    @DisplayName("测试更新离职申请")
    void testUpdateApply() {
        // 先创建申请
        HrResignApplyDTO createDto = new HrResignApplyDTO();
        createDto.setResignType(1);
        createDto.setResignReason("更新前原因");
        createDto.setExpectedLeaveDate(LocalDate.now().plusDays(30));
        createDto.setSubmitNow(false);

        Long id = resignApplyService.submitApply(createDto, ADMIN_USER_ID);
        assertNotNull(id, "Should be created");

        // 更新申请
        HrResignApplyDTO updateDto = new HrResignApplyDTO();
        updateDto.setId(id);
        updateDto.setResignType(2); // 被动离职
        updateDto.setResignReason("更新后原因");
        updateDto.setExpectedLeaveDate(LocalDate.now().plusDays(15));
        updateDto.setWorkHandover("更新后的工作交接说明");

        resignApplyService.updateApply(updateDto, ADMIN_USER_ID);

        // 验证更新
        OaHrResignApply updated = resignApplyMapper.selectById(id);
        assertEquals(2, updated.getResignType(), "Resign type should be updated");
        assertEquals("更新后原因", updated.getResignReason(), "Reason should be updated");
    }

    @Test
    @DisplayName("测试删除离职申请")
    void testDeleteApply() {
        // 先创建申请（草稿状态）
        HrResignApplyDTO dto = new HrResignApplyDTO();
        dto.setResignType(1);
        dto.setResignReason("待删除申请");
        dto.setExpectedLeaveDate(LocalDate.now().plusDays(30));
        dto.setSubmitNow(false);

        Long id = resignApplyService.submitApply(dto, ADMIN_USER_ID);

        // 删除申请
        resignApplyService.deleteApply(id, ADMIN_USER_ID);

        // 验证删除
        OaHrResignApply deleted = resignApplyMapper.selectById(id);
        assertNull(deleted, "Record should be deleted");
    }

    @Test
    @DisplayName("测试获取离职申请详情")
    void testGetDetail() {
        // 先创建申请
        HrResignApplyDTO dto = new HrResignApplyDTO();
        dto.setResignType(3); // 合同到期
        dto.setResignReason("合同到期，不再续签");
        dto.setExpectedLeaveDate(LocalDate.now().plusDays(7));
        dto.setWorkHandover("详情测试工作交接");

        Long id = resignApplyService.submitApply(dto, ADMIN_USER_ID);

        // 查询申请
        HrResignApplyVO found = resignApplyService.getDetail(id);

        assertNotNull(found, "Should be found");
        assertEquals(id, found.getId(), "ID should match");
        assertEquals(3, found.getResignType(), "Resign type should match");
        assertEquals("合同到期，不再续签", found.getResignReason(), "Reason should match");
    }

    @Test
    @DisplayName("测试分页查询离职申请")
    void testGetPage() {
        Page<HrResignApplyVO> page = new Page<>(1, 10);
        IPage<HrResignApplyVO> result = resignApplyService.getPage(page, null, null, null);

        assertNotNull(result, "Page should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(result.getRecords(), "Records should not be null");
    }

    @Test
    @DisplayName("测试添加交接项")
    void testAddHandoverItem() {
        // 先创建申请
        HrResignApplyDTO dto = new HrResignApplyDTO();
        dto.setResignType(1);
        dto.setResignReason("测试添加交接项");
        dto.setExpectedLeaveDate(LocalDate.now().plusDays(30));
        dto.setSubmitNow(false);

        Long id = resignApplyService.submitApply(dto, ADMIN_USER_ID);

        // 添加交接项
        List<OaHrHandoverItem> items = new ArrayList<>();
        OaHrHandoverItem item = new OaHrHandoverItem();
        item.setItemType(3); // 资产设备
        item.setItemName("笔记本电脑");
        item.setItemContent("MacBook Pro 2023款");
        items.add(item);

        resignApplyService.addHandoverItem(id, items);

        // 验证交接项已添加
        HrResignApplyVO detail = resignApplyService.getDetail(id);
        assertTrue(detail.getHandoverItems().size() >= 1, "Should have at least 1 handover item");
    }
}
