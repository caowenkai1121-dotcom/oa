package com.oa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.entity.*;
import com.oa.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工档案控制器
 */
@RestController
@RequestMapping("/employee")
public class OaEmployeeInfoController {

    @Autowired
    private OaEmployeeContractMapper contractMapper;

    @Autowired
    private OaEmployeeEducationMapper educationMapper;

    @Autowired
    private OaEmployeeWorkHistoryMapper workHistoryMapper;

    @Autowired
    private OaEmployeeFamilyMapper familyMapper;

    @Autowired
    private OaEmployeeCertificateMapper certificateMapper;

    // ==================== 合同管理 ====================

    @GetMapping("/contract/list")
    public Result<List<OaEmployeeContract>> getContractList(@RequestParam(required = false) Long userId) {
        LambdaQueryWrapper<OaEmployeeContract> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(OaEmployeeContract::getUserId, userId);
        }
        wrapper.orderByDesc(OaEmployeeContract::getCreateTime);
        return Result.success(contractMapper.selectList(wrapper));
    }

    @GetMapping("/contract/{id}")
    public Result<OaEmployeeContract> getContractDetail(@PathVariable Long id) {
        return Result.success(contractMapper.selectById(id));
    }

    @PostMapping("/contract")
    public Result<Void> createContract(@RequestBody OaEmployeeContract contract) {
        contract.setContractStatus(1); // 默认生效中
        contractMapper.insert(contract);
        return Result.success();
    }

    @PutMapping("/contract")
    public Result<Void> updateContract(@RequestBody OaEmployeeContract contract) {
        contractMapper.updateById(contract);
        return Result.success();
    }

    @DeleteMapping("/contract/{id}")
    public Result<Void> deleteContract(@PathVariable Long id) {
        contractMapper.deleteById(id);
        return Result.success();
    }

    // ==================== 教育经历 ====================

    @GetMapping("/education/list/{userId}")
    public Result<List<OaEmployeeEducation>> getEducationList(@PathVariable Long userId) {
        LambdaQueryWrapper<OaEmployeeEducation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeEducation::getUserId, userId);
        wrapper.orderByDesc(OaEmployeeEducation::getEndDate);
        return Result.success(educationMapper.selectList(wrapper));
    }

    @PostMapping("/education")
    public Result<Void> createEducation(@RequestBody OaEmployeeEducation education) {
        educationMapper.insert(education);
        return Result.success();
    }

    @PutMapping("/education")
    public Result<Void> updateEducation(@RequestBody OaEmployeeEducation education) {
        educationMapper.updateById(education);
        return Result.success();
    }

    @DeleteMapping("/education/{id}")
    public Result<Void> deleteEducation(@PathVariable Long id) {
        educationMapper.deleteById(id);
        return Result.success();
    }

    // ==================== 工作经历 ====================

    @GetMapping("/work-history/list/{userId}")
    public Result<List<OaEmployeeWorkHistory>> getWorkHistoryList(@PathVariable Long userId) {
        LambdaQueryWrapper<OaEmployeeWorkHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeWorkHistory::getUserId, userId);
        wrapper.orderByDesc(OaEmployeeWorkHistory::getEndDate);
        return Result.success(workHistoryMapper.selectList(wrapper));
    }

    @PostMapping("/work-history")
    public Result<Void> createWorkHistory(@RequestBody OaEmployeeWorkHistory workHistory) {
        workHistoryMapper.insert(workHistory);
        return Result.success();
    }

    @PutMapping("/work-history")
    public Result<Void> updateWorkHistory(@RequestBody OaEmployeeWorkHistory workHistory) {
        workHistoryMapper.updateById(workHistory);
        return Result.success();
    }

    @DeleteMapping("/work-history/{id}")
    public Result<Void> deleteWorkHistory(@PathVariable Long id) {
        workHistoryMapper.deleteById(id);
        return Result.success();
    }

    // ==================== 家庭成员 ====================

    @GetMapping("/family/list/{userId}")
    public Result<List<OaEmployeeFamily>> getFamilyList(@PathVariable Long userId) {
        LambdaQueryWrapper<OaEmployeeFamily> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeFamily::getUserId, userId);
        return Result.success(familyMapper.selectList(wrapper));
    }

    @PostMapping("/family")
    public Result<Void> createFamily(@RequestBody OaEmployeeFamily family) {
        familyMapper.insert(family);
        return Result.success();
    }

    @PutMapping("/family")
    public Result<Void> updateFamily(@RequestBody OaEmployeeFamily family) {
        familyMapper.updateById(family);
        return Result.success();
    }

    @DeleteMapping("/family/{id}")
    public Result<Void> deleteFamily(@PathVariable Long id) {
        familyMapper.deleteById(id);
        return Result.success();
    }

    // ==================== 证件管理 ====================

    @GetMapping("/certificate/list/{userId}")
    public Result<List<OaEmployeeCertificate>> getCertificateList(@PathVariable Long userId) {
        LambdaQueryWrapper<OaEmployeeCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaEmployeeCertificate::getUserId, userId);
        wrapper.orderByDesc(OaEmployeeCertificate::getExpireDate);
        return Result.success(certificateMapper.selectList(wrapper));
    }

    @PostMapping("/certificate")
    public Result<Void> createCertificate(@RequestBody OaEmployeeCertificate certificate) {
        certificateMapper.insert(certificate);
        return Result.success();
    }

    @PutMapping("/certificate")
    public Result<Void> updateCertificate(@RequestBody OaEmployeeCertificate certificate) {
        certificateMapper.updateById(certificate);
        return Result.success();
    }

    @DeleteMapping("/certificate/{id}")
    public Result<Void> deleteCertificate(@PathVariable Long id) {
        certificateMapper.deleteById(id);
        return Result.success();
    }
}
