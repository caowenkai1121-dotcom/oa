package com.oa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.AssetDTO;
import com.oa.dto.AssetRecordDTO;
import com.oa.vo.AssetVO;
import com.oa.vo.AssetRecordVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 资产服务接口
 */
public interface OaAssetService {

    /**
     * 新增资产
     */
    AssetVO create(Long userId, AssetDTO dto);

    /**
     * 更新资产
     */
    AssetVO update(Long userId, AssetDTO dto);

    /**
     * 删除资产
     */
    void delete(Long userId, Long id);

    /**
     * 获取资产详情
     */
    AssetVO getById(Long id);

    /**
     * 分页查询资产列表
     */
    Page<AssetVO> getPage(Integer pageNum, Integer pageSize, Integer assetType, Integer status, String keyword);

    /**
     * 导入资产
     */
    void importAssets(Long userId, List<AssetDTO> assets);

    /**
     * 导出资产
     */
    void exportAssets(Integer assetType, Integer status, String keyword, HttpServletResponse response);

    /**
     * 资产领用
     */
    AssetRecordVO receive(Long userId, AssetRecordDTO dto);

    /**
     * 资产归还
     */
    AssetRecordVO returnAsset(Long userId, AssetRecordDTO dto);

    /**
     * 资产维修
     */
    AssetRecordVO repair(Long userId, AssetRecordDTO dto);

    /**
     * 资产报废
     */
    AssetRecordVO scrap(Long userId, AssetRecordDTO dto);

    /**
     * 分页查询操作记录
     */
    Page<AssetRecordVO> getRecordPage(Integer pageNum, Integer pageSize, Long assetId, Integer operationType);

    /**
     * 获取资产操作记录详情
     */
    AssetRecordVO getRecordById(Long id);
}
