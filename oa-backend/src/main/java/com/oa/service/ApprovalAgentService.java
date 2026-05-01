package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.AgentSettingDTO;
import com.oa.dto.PageDTO;
import com.oa.vo.AgentRecordVO;
import com.oa.vo.AgentSettingVO;
import com.oa.vo.ApprovalStatisticsVO;
import com.oa.vo.DeptApprovalStatisticsVO;
import com.oa.vo.PersonalApprovalStatisticsVO;

import java.util.List;

/**
 * 审批代理和统计服务接口
 */
public interface ApprovalAgentService {

    /**
     * 获取代理人设置
     */
    AgentSettingVO getAgentSetting(Long userId);

    /**
     * 设置审批代理人
     */
    void setAgent(Long userId, AgentSettingDTO dto);

    /**
     * 取消审批代理
     */
    void cancelAgent(Long userId);

    /**
     * 获取代理记录
     */
    Page<AgentRecordVO> getAgentRecords(Long userId, PageDTO dto);

    /**
     * 获取审批效率统计
     */
    ApprovalStatisticsVO getApprovalStatistics(String startDate, String endDate);

    /**
     * 获取部门审批统计
     */
    List<DeptApprovalStatisticsVO> getDeptApprovalStatistics(Long deptId);

    /**
     * 获取个人审批统计
     */
    List<PersonalApprovalStatisticsVO> getPersonalApprovalStatistics(String type);
}
