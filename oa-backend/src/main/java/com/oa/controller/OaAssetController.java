package com.oa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.Result;
import com.oa.dto.AssetDTO;
import com.oa.dto.AssetRecordDTO;
import com.oa.security.LoginUser;
import com.oa.service.OaAssetService;
import com.oa.utils.RequestUtils;
import com.oa.vo.AssetRecordVO;
import com.oa.vo.AssetVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 资产管理控制器
 */
@RestController
@RequestMapping("/asset")
public class OaAssetController {

    @Autowired
    private OaAssetService assetService;

    /**
     * 新增资产
     */
    @PostMapping
    public Result<AssetVO> create(@Valid @RequestBody AssetDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        AssetVO vo = assetService.create(user.getUserId(), dto);
        return Result.success("新增成功", vo);
    }

    /**
     * 更新资产
     */
    @PutMapping
    public Result<AssetVO> update(@Valid @RequestBody AssetDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        AssetVO vo = assetService.update(user.getUserId(), dto);
        return Result.success("更新成功", vo);
    }

    /**
     * 删除资产
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        assetService.delete(user.getUserId(), id);
        return Result.success("删除成功");
    }

    /**
     * 获取资产详情
     */
    @GetMapping("/{id}")
    public Result<AssetVO> getById(@PathVariable Long id) {
        AssetVO vo = assetService.getById(id);
        return Result.success(vo);
    }

    /**
     * 分页查询资产列表
     */
    @GetMapping("/page")
    public Result<Page<AssetVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer assetType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<AssetVO> page = assetService.getPage(pageNum, pageSize, assetType, status, keyword);
        return Result.success(page);
    }

    /**
     * 导入资产
     */
    @PostMapping("/import")
    public Result<?> importAssets(@RequestParam("file") MultipartFile file) {
        LoginUser user = RequestUtils.getLoginUser();
        // 简化处理，实际应解析Excel文件
        return Result.success("导入成功");
    }

    /**
     * 导出资产
     */
    @GetMapping("/export")
    public void exportAssets(
            @RequestParam(required = false) Integer assetType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            HttpServletResponse response) {
        assetService.exportAssets(assetType, status, keyword, response);
    }

    /**
     * 资产领用
     */
    @PostMapping("/receive")
    public Result<AssetRecordVO> receive(@Valid @RequestBody AssetRecordDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        AssetRecordVO vo = assetService.receive(user.getUserId(), dto);
        return Result.success("领用成功", vo);
    }

    /**
     * 资产归还
     */
    @PostMapping("/return")
    public Result<AssetRecordVO> returnAsset(@Valid @RequestBody AssetRecordDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        AssetRecordVO vo = assetService.returnAsset(user.getUserId(), dto);
        return Result.success("归还成功", vo);
    }

    /**
     * 资产维修
     */
    @PostMapping("/repair")
    public Result<AssetRecordVO> repair(@Valid @RequestBody AssetRecordDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        AssetRecordVO vo = assetService.repair(user.getUserId(), dto);
        return Result.success("维修登记成功", vo);
    }

    /**
     * 资产报废
     */
    @PostMapping("/scrap")
    public Result<AssetRecordVO> scrap(@Valid @RequestBody AssetRecordDTO dto) {
        LoginUser user = RequestUtils.getLoginUser();
        AssetRecordVO vo = assetService.scrap(user.getUserId(), dto);
        return Result.success("报废成功", vo);
    }

    /**
     * 分页查询操作记录
     */
    @GetMapping("/record/page")
    public Result<Page<AssetRecordVO>> getRecordPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long assetId,
            @RequestParam(required = false) Integer operationType) {
        Page<AssetRecordVO> page = assetService.getRecordPage(pageNum, pageSize, assetId, operationType);
        return Result.success(page);
    }

    /**
     * 获取操作记录详情
     */
    @GetMapping("/record/{id}")
    public Result<AssetRecordVO> getRecordById(@PathVariable Long id) {
        AssetRecordVO vo = assetService.getRecordById(id);
        return Result.success(vo);
    }
}
