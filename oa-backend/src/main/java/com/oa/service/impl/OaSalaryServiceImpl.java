package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.SalaryDTO;
import com.oa.entity.OaSalary;
import com.oa.entity.SysDepartment;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaSalaryMapper;
import com.oa.mapper.SysDepartmentMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaSalaryService;
import com.oa.vo.SalaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 薪资服务实现
 */
@Service
public class OaSalaryServiceImpl implements OaSalaryService {

    @Autowired
    private OaSalaryMapper salaryMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysDepartmentMapper departmentMapper;

    @Override
    public SalaryVO create(Long userId, SalaryDTO dto) {
        // 检查是否已存在
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, dto.getUserId())
                .eq(OaSalary::getYear, dto.getYear())
                .eq(OaSalary::getMonth, dto.getMonth());
        if (salaryMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该员工该月份薪资已存在");
        }

        OaSalary salary = new OaSalary();
        salary.setUserId(dto.getUserId());
        salary.setYear(dto.getYear());
        salary.setMonth(dto.getMonth());
        salary.setBaseSalary(dto.getBaseSalary() != null ? dto.getBaseSalary() : BigDecimal.ZERO);
        salary.setPerformanceSalary(dto.getPerformanceSalary() != null ? dto.getPerformanceSalary() : BigDecimal.ZERO);
        salary.setOvertimePay(dto.getOvertimePay() != null ? dto.getOvertimePay() : BigDecimal.ZERO);
        salary.setBonus(dto.getBonus() != null ? dto.getBonus() : BigDecimal.ZERO);
        salary.setAllowance(dto.getAllowance() != null ? dto.getAllowance() : BigDecimal.ZERO);
        salary.setSocialInsurance(dto.getSocialInsurance() != null ? dto.getSocialInsurance() : BigDecimal.ZERO);
        salary.setHousingFund(dto.getHousingFund() != null ? dto.getHousingFund() : BigDecimal.ZERO);
        salary.setIncomeTax(dto.getIncomeTax() != null ? dto.getIncomeTax() : BigDecimal.ZERO);
        salary.setOtherDeduct(dto.getOtherDeduct() != null ? dto.getOtherDeduct() : BigDecimal.ZERO);
        salary.setRemark(dto.getRemark());
        salary.setStatus(0);
        salary.setCreateBy(userId);

        // 计算实发工资
        BigDecimal totalAdd = salary.getBaseSalary()
                .add(salary.getPerformanceSalary())
                .add(salary.getOvertimePay())
                .add(salary.getBonus())
                .add(salary.getAllowance());
        BigDecimal totalDeduct = salary.getSocialInsurance()
                .add(salary.getHousingFund())
                .add(salary.getIncomeTax())
                .add(salary.getOtherDeduct());
        salary.setActualSalary(totalAdd.subtract(totalDeduct));

        salaryMapper.insert(salary);
        return convertToVO(salary);
    }

    @Override
    public SalaryVO update(Long userId, SalaryDTO dto) {
        OaSalary salary = salaryMapper.selectById(dto.getId());
        if (salary == null) {
            throw new BusinessException("薪资记录不存在");
        }
        if (salary.getStatus() == 1) {
            throw new BusinessException("已发放的薪资不能修改");
        }

        salary.setBaseSalary(dto.getBaseSalary() != null ? dto.getBaseSalary() : BigDecimal.ZERO);
        salary.setPerformanceSalary(dto.getPerformanceSalary() != null ? dto.getPerformanceSalary() : BigDecimal.ZERO);
        salary.setOvertimePay(dto.getOvertimePay() != null ? dto.getOvertimePay() : BigDecimal.ZERO);
        salary.setBonus(dto.getBonus() != null ? dto.getBonus() : BigDecimal.ZERO);
        salary.setAllowance(dto.getAllowance() != null ? dto.getAllowance() : BigDecimal.ZERO);
        salary.setSocialInsurance(dto.getSocialInsurance() != null ? dto.getSocialInsurance() : BigDecimal.ZERO);
        salary.setHousingFund(dto.getHousingFund() != null ? dto.getHousingFund() : BigDecimal.ZERO);
        salary.setIncomeTax(dto.getIncomeTax() != null ? dto.getIncomeTax() : BigDecimal.ZERO);
        salary.setOtherDeduct(dto.getOtherDeduct() != null ? dto.getOtherDeduct() : BigDecimal.ZERO);
        salary.setRemark(dto.getRemark());

        // 重新计算实发工资
        BigDecimal totalAdd = salary.getBaseSalary()
                .add(salary.getPerformanceSalary())
                .add(salary.getOvertimePay())
                .add(salary.getBonus())
                .add(salary.getAllowance());
        BigDecimal totalDeduct = salary.getSocialInsurance()
                .add(salary.getHousingFund())
                .add(salary.getIncomeTax())
                .add(salary.getOtherDeduct());
        salary.setActualSalary(totalAdd.subtract(totalDeduct));

        salaryMapper.updateById(salary);
        return convertToVO(salary);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaSalary salary = salaryMapper.selectById(id);
        if (salary == null) {
            throw new BusinessException("薪资记录不存在");
        }
        if (salary.getStatus() == 1) {
            throw new BusinessException("已发放的薪资不能删除");
        }
        salaryMapper.deleteById(id);
    }

    @Override
    public SalaryVO getById(Long id) {
        OaSalary salary = salaryMapper.selectById(id);
        return salary != null ? convertToVO(salary) : null;
    }

    @Override
    public Page<SalaryVO> getPage(Integer pageNum, Integer pageSize, Long userId, Integer year, Integer month) {
        Page<OaSalary> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(OaSalary::getUserId, userId);
        }
        if (year != null) {
            wrapper.eq(OaSalary::getYear, year);
        }
        if (month != null) {
            wrapper.eq(OaSalary::getMonth, month);
        }
        wrapper.orderByDesc(OaSalary::getYear, OaSalary::getMonth);
        Page<OaSalary> result = salaryMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Page<SalaryVO> getMySalary(Long userId, Integer pageNum, Integer pageSize, Integer year, Integer month) {
        Page<OaSalary> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getUserId, userId);
        if (year != null) {
            wrapper.eq(OaSalary::getYear, year);
        }
        if (month != null) {
            wrapper.eq(OaSalary::getMonth, month);
        }
        wrapper.orderByDesc(OaSalary::getYear, OaSalary::getMonth);
        Page<OaSalary> result = salaryMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public void publish(Long userId, Long id) {
        OaSalary salary = salaryMapper.selectById(id);
        if (salary == null) {
            throw new BusinessException("薪资记录不存在");
        }
        if (salary.getStatus() == 1) {
            throw new BusinessException("薪资已发放");
        }
        salary.setStatus(1);
        salaryMapper.updateById(salary);
    }

    @Override
    public void batchPublish(Long userId, Integer year, Integer month) {
        LambdaQueryWrapper<OaSalary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaSalary::getYear, year)
                .eq(OaSalary::getMonth, month)
                .eq(OaSalary::getStatus, 0);
        for (OaSalary salary : salaryMapper.selectList(wrapper)) {
            salary.setStatus(1);
            salaryMapper.updateById(salary);
        }
    }

    private Page<SalaryVO> convertPage(Page<OaSalary> page) {
        Page<SalaryVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private SalaryVO convertToVO(OaSalary salary) {
        SalaryVO vo = new SalaryVO();
        vo.setId(salary.getId());
        vo.setUserId(salary.getUserId());
        vo.setYear(salary.getYear());
        vo.setMonth(salary.getMonth());
        vo.setBaseSalary(salary.getBaseSalary());
        vo.setPerformanceSalary(salary.getPerformanceSalary());
        vo.setOvertimePay(salary.getOvertimePay());
        vo.setBonus(salary.getBonus());
        vo.setAllowance(salary.getAllowance());
        vo.setSocialInsurance(salary.getSocialInsurance());
        vo.setHousingFund(salary.getHousingFund());
        vo.setIncomeTax(salary.getIncomeTax());
        vo.setOtherDeduct(salary.getOtherDeduct());
        vo.setActualSalary(salary.getActualSalary());
        vo.setStatus(salary.getStatus());
        vo.setStatusText(salary.getStatus() == 1 ? "已发放" : "未发放");
        vo.setRemark(salary.getRemark());
        vo.setCreateTime(salary.getCreateTime());

        // 获取用户信息
        SysUser user = userMapper.selectById(salary.getUserId());
        if (user != null) {
            vo.setUserName(user.getRealName());
            if (user.getDeptId() != null) {
                SysDepartment dept = departmentMapper.selectById(user.getDeptId());
                if (dept != null) {
                    vo.setDeptName(dept.getDeptName());
                }
            }
        }

        return vo;
    }
}
