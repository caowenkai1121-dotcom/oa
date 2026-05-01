package com.oa.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.AgentSettingDTO;
import com.oa.dto.PageDTO;
import com.oa.service.ApprovalAgentService;
import com.oa.vo.AgentRecordVO;
import com.oa.vo.AgentSettingVO;
import com.oa.vo.ApprovalStatisticsVO;
import com.oa.vo.DeptApprovalStatisticsVO;
import com.oa.vo.PersonalApprovalStatisticsVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审批代理和统计服务实现
 */
@Service
public class ApprovalAgentServiceImpl implements ApprovalAgentService {

    // 临时存储代理设置
    private final Map<Long, AgentSettingVO> agentSettings = new HashMap<>();

    @Override
    public AgentSettingVO getAgentSetting(Long userId) {
        return agentSettings.get(userId);
    }

    @Override
    public void setAgent(Long userId, AgentSettingDTO dto) {
        AgentSettingVO vo = new AgentSettingVO();
        vo.setUserId(dto.getUserId());
        vo.setStartDate(dto.getStartDate());
        vo.setEndDate(dto.getEndDate());
        vo.setScope(dto.getScope());
        vo.setReason(dto.getReason());
        vo.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        vo.setProxyCount(0);
        agentSettings.put(userId, vo);
    }

    @Override
    public void cancelAgent(Long userId) {
        agentSettings.remove(userId);
    }

    @Override
    public Page<AgentRecordVO> getAgentRecords(Long userId, PageDTO dto) {
        List<AgentRecordVO> records = new ArrayList<>();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        for (int i = 0; i < 10; i++) {
            AgentRecordVO record = new AgentRecordVO();
            record.setId((long) (i + 1));
            record.setTitle("请假申请 - " + (i + 1) + "天");
            record.setBusinessType(1);
            record.setBusinessTypeText("请假");
            record.setOriginalApproverId(userId);
            record.setOriginalApproverName("申请人");
            record.setProxyApproverId(1L);
            record.setProxyApproverName("代理人");
            record.setAction(i % 2 == 0 ? 1 : 2);
            record.setActionText(i % 2 == 0 ? "同意" : "拒绝");
            record.setProxyTime(now);
            record.setRecordId((long) (i + 1));
            records.add(record);
        }

        Page<AgentRecordVO> page = new Page<>(dto.getPageNum(), dto.getPageSize(), records.size());
        page.setRecords(records);
        return page;
    }

    @Override
    public ApprovalStatisticsVO getApprovalStatistics(String startDate, String endDate) {
        ApprovalStatisticsVO vo = new ApprovalStatisticsVO();
        vo.setTotalCount(750);
        vo.setPassedCount(620);
        vo.setRejectedCount(130);
        vo.setTimeoutCount(25);
        vo.setAvgProcessTime(8);
        vo.setAvgProcessTimeTrend(-5);
        vo.setPassRate(83);
        vo.setOnTimeRate(92);
        return vo;
    }

    @Override
    public List<DeptApprovalStatisticsVO> getDeptApprovalStatistics(Long deptId) {
        List<DeptApprovalStatisticsVO> list = new ArrayList<>();

        String[] depts = {"技术部", "产品部", "运营部", "市场部", "人事部", "财务部"};
        for (int i = 0; i < depts.length; i++) {
            DeptApprovalStatisticsVO vo = new DeptApprovalStatisticsVO();
            vo.setDeptId((long) (i + 1));
            vo.setDeptName(depts[i]);
            vo.setTotalCount(50 + i * 10);
            vo.setPassedCount(40 + i * 8);
            vo.setRejectedCount(10 + i * 2);
            vo.setPendingCount(5 + i);
            vo.setPassRate(80 + i);
            vo.setAvgProcessTime(6 + i);
            vo.setTimeoutCount(2 + i);
            list.add(vo);
        }

        return list;
    }

    @Override
    public List<PersonalApprovalStatisticsVO> getPersonalApprovalStatistics(String type) {
        List<PersonalApprovalStatisticsVO> list = new ArrayList<>();

        String[] names = {"张三", "李四", "王五", "赵六", "钱七", "孙八"};
        String[] depts = {"技术部", "产品部", "运营部", "市场部", "人事部", "财务部"};

        for (int i = 0; i < names.length; i++) {
            PersonalApprovalStatisticsVO vo = new PersonalApprovalStatisticsVO();
            vo.setUserId((long) (i + 1));
            vo.setUserName(names[i]);
            vo.setDeptName(depts[i]);
            if ("count".equals(type)) {
                vo.setApprovalCount(50 - i * 5);
                vo.setAvgTime(null);
            } else {
                vo.setApprovalCount(null);
                vo.setAvgTime(4 + i);
            }
            list.add(vo);
        }

        return list;
    }
}
