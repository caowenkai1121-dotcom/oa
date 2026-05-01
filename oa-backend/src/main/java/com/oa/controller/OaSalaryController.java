package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.SalaryDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaSalaryService;
import com.oa.utils.RequestUtils;
import com.oa.vo.SalaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 薪资控制器
 */
@RestController
@RequestMapping("/salary")
public class OaSalaryController {

    @Autowired
    private OaSalaryService salaryService;

    /**
     * 创建薪资记录
     */
    @PostMapping
    public Result<SalaryVO> create(@Valid @RequestBody SalaryDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        SalaryVO vo = salaryService.create(user.getUserId(), dto);
        return Result.success("创建成功", vo);
    }

    /**
     * 更新薪资记录
     */
    @PutMapping
    public Result<SalaryVO> update(@Valid @RequestBody SalaryDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        SalaryVO vo = salaryService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除薪资记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        salaryService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取薪资详情
     */
    @GetMapping("/{id}")
    public Result<SalaryVO> getById(@PathVariable Long id) {
        SalaryVO vo = salaryService.getById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询薪资列表(管理员)
     */
    @GetMapping("/page")
    public Result<Page<SalaryVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        Page<SalaryVO> page = salaryService.getPage(pageNum, pageSize, userId, year, month);
        return Result.success(page);
    }

    /**
     * 获取我的薪资列表
     */
    @GetMapping("/my")
    public Result<Page<SalaryVO>> getMySalary(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        LoginUser user = RequestUtils.getLoginUser();
        Page<SalaryVO> page = salaryService.getMySalary(user.getUserId(), pageNum, pageSize, year, month);
        return Result.success(page);
    }

    /**
     * 发放薪资
     */
    @PostMapping("/publish/{id}")
    public Result<?> publish(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        salaryService.publish(user.getUserId(), id);
        return Result.success("发放成功");
    }

    /**
     * 批量发放薪资
     */
    @PostMapping("/publish/batch")
    public Result<?> batchPublish(@RequestParam Integer year, @RequestParam Integer month) {
        LoginUser user = RequestUtils.getLoginUser();
        salaryService.batchPublish(user.getUserId(), year, month);
        return Result.success("批量发放成功");
    }
}
