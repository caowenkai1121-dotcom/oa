package com.oa.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.HrRegularApplyDTO;
import com.oa.entity.OaHrRegularApply;
import com.oa.mapper.OaHrRegularApplyMapper;
import com.oa.vo.HrRegularApplyVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 转正申请服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class OaHrRegularApplyServiceTest {

    @Autowired
    private OaHrRegularApplyService regularApplyService;

    @Autowired
    private OaHrRegularApplyMapper regularApplyMapper;

    private static final Long ADMIN_USER_ID = 1L;

    @Test
    @DisplayName("测试提交转正申请")
    void testSubmitApply() {
        HrRegularApplyDTO dto = new HrRegularApplyDTO();
        dto.setRegularDate(LocalDate.now().plusDays(7));
        dto.setWorkSummary("试用期工作总结：完成了项目开发任务");
        dto.setAchievements("主要成果：独立完成了用户模块开发");
        dto.setSelfEvaluation("自我评价：工作认真负责，技术能力达标");
        dto.setImprovements("改进方向：需要加强沟通能力");
        dto.setSubmitNow(false);

        Long id = regularApplyService.submitApply(dto, ADMIN_USER_ID);

        assertNotNull(id, "ID should be generated");

        // 验证记录已创建
        OaHrRegularApply saved = regularApplyMapper.selectById(id);
        assertNotNull(saved, "Regular apply should be saved");
        assertEquals("试用期工作总结：完成了项目开发任务", saved.getWorkSummary(), "Work summary should match");
        assertEquals(0, saved.getStatus(), "Status should be draft");
    }

    @Test
    @DisplayName("测试更新转正申请")
    void testUpdateApply() {
        // 先创建申请
        HrRegularApplyDTO createDto = new HrRegularApplyDTO();
        createDto.setRegularDate(LocalDate.now().plusDays(7));
        createDto.setWorkSummary("更新前的工作总结");
        createDto.setSubmitNow(false);

        Long id = regularApplyService.submitApply(createDto, ADMIN_USER_ID);
        assertNotNull(id, "Should be created");

        // 更新申请
        HrRegularApplyDTO updateDto = new HrRegularApplyDTO();
        updateDto.setId(id);
        updateDto.setRegularDate(LocalDate.now().plusDays(10));
        updateDto.setWorkSummary("更新后的工作总结");
        updateDto.setAchievements("更新后的成果");
        updateDto.setSelfEvaluation("更新后的自我评价");

        regularApplyService.updateApply(updateDto, ADMIN_USER_ID);

        // 验证更新
        OaHrRegularApply updated = regularApplyMapper.selectById(id);
        assertEquals("更新后的工作总结", updated.getWorkSummary(), "Work summary should be updated");
        assertEquals("更新后的成果", updated.getAchievements(), "Achievements should be updated");
    }

    @Test
    @DisplayName("测试删除转正申请")
    void testDeleteApply() {
        // 先创建申请（草稿状态）
        HrRegularApplyDTO dto = new HrRegularApplyDTO();
        dto.setRegularDate(LocalDate.now().plusDays(7));
        dto.setWorkSummary("待删除的转正申请");
        dto.setSubmitNow(false);

        Long id = regularApplyService.submitApply(dto, ADMIN_USER_ID);

        // 删除申请
        regularApplyService.deleteApply(id, ADMIN_USER_ID);

        // 验证删除
        OaHrRegularApply deleted = regularApplyMapper.selectById(id);
        assertNull(deleted, "Record should be deleted");
    }

    @Test
    @DisplayName("测试获取转正申请详情")
    void testGetDetail() {
        // 先创建申请
        HrRegularApplyDTO dto = new HrRegularApplyDTO();
        dto.setRegularDate(LocalDate.now().plusDays(7));
        dto.setWorkSummary("详情测试工作总结");
        dto.setAchievements("详情测试成果");
        dto.setSelfEvaluation("详情测试自我评价");

        Long id = regularApplyService.submitApply(dto, ADMIN_USER_ID);

        // 查询申请
        HrRegularApplyVO found = regularApplyService.getDetail(id);

        assertNotNull(found, "Should be found");
        assertEquals(id, found.getId(), "ID should match");
        assertEquals("详情测试工作总结", found.getWorkSummary(), "Work summary should match");
    }

    @Test
    @DisplayName("测试分页查询转正申请")
    void testGetPage() {
        Page<HrRegularApplyVO> page = new Page<>(1, 10);
        IPage<HrRegularApplyVO> result = regularApplyService.getPage(page, null, null, null);

        assertNotNull(result, "Page should not be null");
        assertTrue(result.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(result.getRecords(), "Records should not be null");
    }
}
