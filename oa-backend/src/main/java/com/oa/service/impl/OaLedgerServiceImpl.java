package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.LedgerDTO;
import com.oa.entity.OaLedger;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaLedgerMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaLedgerService;
import com.oa.vo.LedgerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 台账服务实现
 */
@Service
public class OaLedgerServiceImpl implements OaLedgerService {

    @Autowired
    private OaLedgerMapper ledgerMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public LedgerVO create(Long userId, LedgerDTO dto) {
        OaLedger ledger = new OaLedger();
        ledger.setBusinessDate(dto.getBusinessDate());
        ledger.setBusinessType(dto.getBusinessType());
        ledger.setCategory(dto.getCategory());
        ledger.setSummary(dto.getSummary());
        ledger.setAmount(dto.getAmount());
        ledger.setCounterparty(dto.getCounterparty());
        ledger.setRefNo(dto.getRefNo());
        ledger.setRemark(dto.getRemark());
        ledger.setAttachment(dto.getAttachment());
        ledger.setCreateBy(userId);
        ledgerMapper.insert(ledger);
        return convertToVO(ledger);
    }

    @Override
    public LedgerVO update(Long userId, LedgerDTO dto) {
        OaLedger ledger = ledgerMapper.selectById(dto.getId());
        if (ledger == null) {
            throw new BusinessException("台账记录不存在");
        }

        ledger.setBusinessDate(dto.getBusinessDate());
        ledger.setBusinessType(dto.getBusinessType());
        ledger.setCategory(dto.getCategory());
        ledger.setSummary(dto.getSummary());
        ledger.setAmount(dto.getAmount());
        ledger.setCounterparty(dto.getCounterparty());
        ledger.setRefNo(dto.getRefNo());
        ledger.setRemark(dto.getRemark());
        ledger.setAttachment(dto.getAttachment());
        ledgerMapper.updateById(ledger);
        return convertToVO(ledger);
    }

    @Override
    public void delete(Long id) {
        OaLedger ledger = ledgerMapper.selectById(id);
        if (ledger == null) {
            throw new BusinessException("台账记录不存在");
        }
        ledgerMapper.deleteById(id);
    }

    @Override
    public LedgerVO getById(Long id) {
        OaLedger ledger = ledgerMapper.selectById(id);
        return ledger != null ? convertToVO(ledger) : null;
    }

    @Override
    public Page<LedgerVO> getPage(Integer pageNum, Integer pageSize, Integer businessType,
                                   String category, LocalDate startDate, LocalDate endDate) {
        Page<OaLedger> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaLedger> wrapper = new LambdaQueryWrapper<>();
        if (businessType != null) {
            wrapper.eq(OaLedger::getBusinessType, businessType);
        }
        if (category != null && !category.isEmpty()) {
            wrapper.like(OaLedger::getCategory, category);
        }
        if (startDate != null) {
            wrapper.ge(OaLedger::getBusinessDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(OaLedger::getBusinessDate, endDate);
        }
        wrapper.orderByDesc(OaLedger::getBusinessDate);
        Page<OaLedger> result = ledgerMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    public Map<String, BigDecimal> getStatistics(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<OaLedger> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(OaLedger::getBusinessDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(OaLedger::getBusinessDate, endDate);
        }
        List<OaLedger> records = ledgerMapper.selectList(wrapper);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (OaLedger record : records) {
            if (record.getBusinessType() == 1) {
                totalIncome = totalIncome.add(record.getAmount());
            } else {
                totalExpense = totalExpense.add(record.getAmount());
            }
        }

        Map<String, BigDecimal> result = new HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("totalExpense", totalExpense);
        result.put("balance", totalIncome.subtract(totalExpense));
        return result;
    }

    private Page<LedgerVO> convertPage(Page<OaLedger> page) {
        Page<LedgerVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private LedgerVO convertToVO(OaLedger ledger) {
        LedgerVO vo = new LedgerVO();
        vo.setId(ledger.getId());
        vo.setBusinessDate(ledger.getBusinessDate());
        vo.setBusinessType(ledger.getBusinessType());
        vo.setBusinessTypeText(ledger.getBusinessType() == 1 ? "收入" : "支出");
        vo.setCategory(ledger.getCategory());
        vo.setSummary(ledger.getSummary());
        vo.setAmount(ledger.getAmount());
        vo.setCounterparty(ledger.getCounterparty());
        vo.setRefNo(ledger.getRefNo());
        vo.setRemark(ledger.getRemark());
        vo.setAttachment(ledger.getAttachment());
        vo.setCreateBy(ledger.getCreateBy());
        vo.setCreateTime(ledger.getCreateTime());

        if (ledger.getCreateBy() != null) {
            SysUser user = userMapper.selectById(ledger.getCreateBy());
            if (user != null) {
                vo.setCreateByName(user.getRealName());
            }
        }

        return vo;
    }
}
