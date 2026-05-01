package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.LedgerDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaLedgerService;
import com.oa.utils.RequestUtils;
import com.oa.vo.LedgerVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * 台账控制器
 */
@RestController
@RequestMapping("/ledger")
public class OaLedgerController {

    @Autowired
    private OaLedgerService ledgerService;

    /**
     * 创建台账记录
     */
    @PostMapping
    public Result<LedgerVO> create(@Valid @RequestBody LedgerDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        LedgerVO vo = ledgerService.create(user.getUserId(), dto);
        return Result.success("创建成功", vo);
    }

    /**
     * 更新台账记录
     */
    @PutMapping
    public Result<LedgerVO> update(@Valid @RequestBody LedgerDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        LedgerVO vo = ledgerService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除台账记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        ledgerService.delete(id);
        return Result.success("删除成功");
    }

    /**
     * 获取台账详情
     */
    @GetMapping("/{id}")
    public Result<LedgerVO> getById(@PathVariable Long id) {
        LedgerVO vo = ledgerService.getById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询台账列表
     */
    @GetMapping("/page")
    public Result<Page<LedgerVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer businessType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<LedgerVO> page = ledgerService.getPage(pageNum, pageSize, businessType, category, startDate, endDate);
        return Result.success(page);
    }

    /**
     * 获取收支统计
     */
    @GetMapping("/statistics")
    public Result<Map<String, BigDecimal>> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Map<String, BigDecimal> statistics = ledgerService.getStatistics(startDate, endDate);
        return Result.success(statistics);
    }
}
