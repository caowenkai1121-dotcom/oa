package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.dto.AssetDTO;
import com.oa.dto.AssetRecordDTO;
import com.oa.entity.OaAsset;
import com.oa.entity.OaAssetRecord;
import com.oa.entity.SysDepartment;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.OaAssetMapper;
import com.oa.mapper.OaAssetRecordMapper;
import com.oa.mapper.SysDepartmentMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.OaAssetService;
import com.oa.vo.AssetRecordVO;
import com.oa.vo.AssetVO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 资产服务实现
 */
@Slf4j
@Service
public class OaAssetServiceImpl implements OaAssetService {

    @Autowired
    private OaAssetMapper assetMapper;

    @Autowired
    private OaAssetRecordMapper recordMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysDepartmentMapper deptMapper;

    @Override
    public AssetVO create(Long userId, AssetDTO dto) {
        log.info("创建资产开始, userId={}, dto={}", userId, dto);
        try {
            // 检查资产编码是否重复
            LambdaQueryWrapper<OaAsset> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OaAsset::getAssetCode, dto.getAssetCode());
            Long count = assetMapper.selectCount(wrapper);
            log.info("检查编码重复, count={}", count);
            if (count != null && count > 0) {
                throw new BusinessException("资产编码已存在");
            }

            OaAsset asset = new OaAsset();
            asset.setAssetCode(dto.getAssetCode());
            asset.setAssetName(dto.getAssetName());
            asset.setAssetType(dto.getAssetType());
            asset.setBrand(dto.getBrand());
            asset.setModel(dto.getModel());
            asset.setSpecification(dto.getSpecification());
            asset.setUnit(dto.getUnit());
            asset.setPurchaseDate(dto.getPurchaseDate());
            asset.setPurchasePrice(dto.getPurchasePrice());
            asset.setSupplier(dto.getSupplier());
            asset.setWarrantyPeriod(dto.getWarrantyPeriod());
            asset.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
            asset.setDeptId(dto.getDeptId());
            asset.setDeptName(dto.getDeptName());
            asset.setUserId(dto.getUserId());
            asset.setUserName(dto.getUserName());
            asset.setLocation(dto.getLocation());
            asset.setRemark(dto.getRemark());
            log.info("准备插入资产: {}", asset);
            int result = assetMapper.insert(asset);
            log.info("插入结果: {}, id={}", result, asset.getId());
            return convertToVO(asset);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("创建资产异常", e);
            throw new BusinessException("创建资产失败: " + e.getMessage());
        }
    }

    @Override
    public AssetVO update(Long userId, AssetDTO dto) {
        OaAsset asset = assetMapper.selectById(dto.getId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }

        // 检查资产编码是否重复
        if (!asset.getAssetCode().equals(dto.getAssetCode())) {
            LambdaQueryWrapper<OaAsset> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OaAsset::getAssetCode, dto.getAssetCode());
            if (assetMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("资产编码已存在");
            }
        }

        asset.setAssetCode(dto.getAssetCode());
        asset.setAssetName(dto.getAssetName());
        asset.setAssetType(dto.getAssetType());
        asset.setBrand(dto.getBrand());
        asset.setModel(dto.getModel());
        asset.setSpecification(dto.getSpecification());
        asset.setUnit(dto.getUnit());
        asset.setPurchaseDate(dto.getPurchaseDate());
        asset.setPurchasePrice(dto.getPurchasePrice());
        asset.setSupplier(dto.getSupplier());
        asset.setWarrantyPeriod(dto.getWarrantyPeriod());
        asset.setDeptId(dto.getDeptId());
        asset.setDeptName(dto.getDeptName());
        asset.setUserId(dto.getUserId());
        asset.setUserName(dto.getUserName());
        asset.setLocation(dto.getLocation());
        asset.setRemark(dto.getRemark());
        assetMapper.updateById(asset);
        return convertToVO(asset);
    }

    @Override
    public void delete(Long userId, Long id) {
        OaAsset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() == 1) {
            throw new BusinessException("在用资产不能删除，请先归还");
        }
        assetMapper.deleteById(id);
    }

    @Override
    public AssetVO getById(Long id) {
        OaAsset asset = assetMapper.selectById(id);
        return asset != null ? convertToVO(asset) : null;
    }

    @Override
    public Page<AssetVO> getPage(Integer pageNum, Integer pageSize, Integer assetType, Integer status, String keyword) {
        Page<OaAsset> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaAsset> wrapper = new LambdaQueryWrapper<>();
        if (assetType != null) {
            wrapper.eq(OaAsset::getAssetType, assetType);
        }
        if (status != null) {
            wrapper.eq(OaAsset::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(OaAsset::getAssetCode, keyword)
                    .or().like(OaAsset::getAssetName, keyword)
                    .or().like(OaAsset::getBrand, keyword)
                    .or().like(OaAsset::getModel, keyword));
        }
        wrapper.orderByDesc(OaAsset::getCreateTime);
        Page<OaAsset> result = assetMapper.selectPage(page, wrapper);
        return convertPage(result);
    }

    @Override
    @Transactional
    public void importAssets(Long userId, List<AssetDTO> assets) {
        for (AssetDTO dto : assets) {
            try {
                create(userId, dto);
            } catch (BusinessException e) {
                // 跳过重复的资产编码
            }
        }
    }

    @Override
    public void exportAssets(Integer assetType, Integer status, String keyword, HttpServletResponse response) {
        LambdaQueryWrapper<OaAsset> wrapper = new LambdaQueryWrapper<>();
        if (assetType != null) {
            wrapper.eq(OaAsset::getAssetType, assetType);
        }
        if (status != null) {
            wrapper.eq(OaAsset::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(OaAsset::getAssetCode, keyword)
                    .or().like(OaAsset::getAssetName, keyword)
                    .or().like(OaAsset::getBrand, keyword)
                    .or().like(OaAsset::getModel, keyword));
        }
        wrapper.orderByDesc(OaAsset::getCreateTime);
        List<OaAsset> assets = assetMapper.selectList(wrapper);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("资产列表");

            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"资产编码", "资产名称", "资产类型", "品牌", "型号", "规格", "单位",
                    "购置日期", "购置价格", "供应商", "状态", "使用人", "存放位置", "备注"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // 填充数据
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (int i = 0; i < assets.size(); i++) {
                OaAsset asset = assets.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(asset.getAssetCode());
                row.createCell(1).setCellValue(asset.getAssetName());
                row.createCell(2).setCellValue(getAssetTypeName(asset.getAssetType()));
                row.createCell(3).setCellValue(asset.getBrand() != null ? asset.getBrand() : "");
                row.createCell(4).setCellValue(asset.getModel() != null ? asset.getModel() : "");
                row.createCell(5).setCellValue(asset.getSpecification() != null ? asset.getSpecification() : "");
                row.createCell(6).setCellValue(asset.getUnit() != null ? asset.getUnit() : "");
                row.createCell(7).setCellValue(asset.getPurchaseDate() != null ? asset.getPurchaseDate().format(dateFormatter) : "");
                row.createCell(8).setCellValue(asset.getPurchasePrice() != null ? asset.getPurchasePrice().doubleValue() : 0);
                row.createCell(9).setCellValue(asset.getSupplier() != null ? asset.getSupplier() : "");
                row.createCell(10).setCellValue(getStatusText(asset.getStatus()));
                row.createCell(11).setCellValue(asset.getUserName() != null ? asset.getUserName() : "");
                row.createCell(12).setCellValue(asset.getLocation() != null ? asset.getLocation() : "");
                row.createCell(13).setCellValue(asset.getRemark() != null ? asset.getRemark() : "");
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode("资产列表.xlsx", StandardCharsets.UTF_8));
            workbook.write(response.getOutputStream());
        } catch (IOException e) {
            throw new BusinessException("导出失败");
        }
    }

    @Override
    @Transactional
    public AssetRecordVO receive(Long userId, AssetRecordDTO dto) {
        OaAsset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() == 1) {
            throw new BusinessException("资产正在使用中，无法领用");
        }
        if (asset.getStatus() == 3) {
            throw new BusinessException("资产已报废，无法领用");
        }

        SysUser operator = userMapper.selectById(userId);
        SysUser toUser = dto.getToUserId() != null ? userMapper.selectById(dto.getToUserId()) : operator;

        // 创建领用记录
        OaAssetRecord record = new OaAssetRecord();
        record.setAssetId(asset.getId());
        record.setAssetCode(asset.getAssetCode());
        record.setAssetName(asset.getAssetName());
        record.setOperationType(1);
        record.setOperatorId(userId);
        record.setOperatorName(operator.getRealName());
        record.setFromUserId(asset.getUserId());
        record.setFromUserName(asset.getUserName());
        record.setToUserId(toUser.getId());
        record.setToUserName(toUser.getRealName());
        record.setReason(dto.getReason());
        record.setStatus(1);
        recordMapper.insert(record);

        // 更新资产状态
        asset.setStatus(1);
        asset.setUserId(toUser.getId());
        asset.setUserName(toUser.getRealName());
        if (toUser.getDeptId() != null) {
            asset.setDeptId(toUser.getDeptId());
            SysDepartment dept = deptMapper.selectById(toUser.getDeptId());
            if (dept != null) {
                asset.setDeptName(dept.getDeptName());
            }
        }
        assetMapper.updateById(asset);

        return convertRecordToVO(record);
    }

    @Override
    @Transactional
    public AssetRecordVO returnAsset(Long userId, AssetRecordDTO dto) {
        OaAsset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() != 1) {
            throw new BusinessException("资产不在使用中，无需归还");
        }

        SysUser operator = userMapper.selectById(userId);

        // 创建归还记录
        OaAssetRecord record = new OaAssetRecord();
        record.setAssetId(asset.getId());
        record.setAssetCode(asset.getAssetCode());
        record.setAssetName(asset.getAssetName());
        record.setOperationType(2);
        record.setOperatorId(userId);
        record.setOperatorName(operator.getRealName());
        record.setFromUserId(asset.getUserId());
        record.setFromUserName(asset.getUserName());
        record.setReason(dto.getReason());
        record.setStatus(1);
        recordMapper.insert(record);

        // 更新资产状态
        asset.setStatus(0);
        asset.setUserId(null);
        asset.setUserName(null);
        assetMapper.updateById(asset);

        return convertRecordToVO(record);
    }

    @Override
    @Transactional
    public AssetRecordVO repair(Long userId, AssetRecordDTO dto) {
        OaAsset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() == 3) {
            throw new BusinessException("资产已报废，无法维修");
        }

        SysUser operator = userMapper.selectById(userId);

        // 创建维修记录
        OaAssetRecord record = new OaAssetRecord();
        record.setAssetId(asset.getId());
        record.setAssetCode(asset.getAssetCode());
        record.setAssetName(asset.getAssetName());
        record.setOperationType(3);
        record.setOperatorId(userId);
        record.setOperatorName(operator.getRealName());
        record.setReason(dto.getReason());
        record.setCost(dto.getCost());
        record.setResult(dto.getResult());
        record.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        recordMapper.insert(record);

        // 更新资产状态为维修中
        if (record.getStatus() == 0) {
            asset.setStatus(2);
            assetMapper.updateById(asset);
        }

        return convertRecordToVO(record);
    }

    @Override
    @Transactional
    public AssetRecordVO scrap(Long userId, AssetRecordDTO dto) {
        OaAsset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() == 3) {
            throw new BusinessException("资产已报废");
        }

        SysUser operator = userMapper.selectById(userId);

        // 创建报废记录
        OaAssetRecord record = new OaAssetRecord();
        record.setAssetId(asset.getId());
        record.setAssetCode(asset.getAssetCode());
        record.setAssetName(asset.getAssetName());
        record.setOperationType(4);
        record.setOperatorId(userId);
        record.setOperatorName(operator.getRealName());
        record.setFromUserId(asset.getUserId());
        record.setFromUserName(asset.getUserName());
        record.setReason(dto.getReason());
        record.setResult(dto.getResult());
        record.setStatus(1);
        recordMapper.insert(record);

        // 更新资产状态为报废
        asset.setStatus(3);
        asset.setUserId(null);
        asset.setUserName(null);
        assetMapper.updateById(asset);

        return convertRecordToVO(record);
    }

    @Override
    public Page<AssetRecordVO> getRecordPage(Integer pageNum, Integer pageSize, Long assetId, Integer operationType) {
        Page<OaAssetRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OaAssetRecord> wrapper = new LambdaQueryWrapper<>();
        if (assetId != null) {
            wrapper.eq(OaAssetRecord::getAssetId, assetId);
        }
        if (operationType != null) {
            wrapper.eq(OaAssetRecord::getOperationType, operationType);
        }
        wrapper.orderByDesc(OaAssetRecord::getCreateTime);
        Page<OaAssetRecord> result = recordMapper.selectPage(page, wrapper);
        return convertRecordPage(result);
    }

    @Override
    public AssetRecordVO getRecordById(Long id) {
        OaAssetRecord record = recordMapper.selectById(id);
        return record != null ? convertRecordToVO(record) : null;
    }

    private Page<AssetVO> convertPage(Page<OaAsset> page) {
        Page<AssetVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertToVO).toList());
        return voPage;
    }

    private AssetVO convertToVO(OaAsset asset) {
        AssetVO vo = new AssetVO();
        vo.setId(asset.getId());
        vo.setAssetCode(asset.getAssetCode());
        vo.setAssetName(asset.getAssetName());
        vo.setAssetType(asset.getAssetType());
        vo.setAssetTypeName(getAssetTypeName(asset.getAssetType()));
        vo.setBrand(asset.getBrand());
        vo.setModel(asset.getModel());
        vo.setSpecification(asset.getSpecification());
        vo.setUnit(asset.getUnit());
        vo.setPurchaseDate(asset.getPurchaseDate());
        vo.setPurchasePrice(asset.getPurchasePrice());
        vo.setSupplier(asset.getSupplier());
        vo.setWarrantyPeriod(asset.getWarrantyPeriod());
        vo.setStatus(asset.getStatus());
        vo.setStatusText(getStatusText(asset.getStatus()));
        vo.setDeptId(asset.getDeptId());
        vo.setDeptName(asset.getDeptName());
        vo.setUserId(asset.getUserId());
        vo.setUserName(asset.getUserName());
        vo.setLocation(asset.getLocation());
        vo.setRemark(asset.getRemark());
        vo.setCreateTime(asset.getCreateTime());
        vo.setUpdateTime(asset.getUpdateTime());
        return vo;
    }

    private Page<AssetRecordVO> convertRecordPage(Page<OaAssetRecord> page) {
        Page<AssetRecordVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream().map(this::convertRecordToVO).toList());
        return voPage;
    }

    private AssetRecordVO convertRecordToVO(OaAssetRecord record) {
        AssetRecordVO vo = new AssetRecordVO();
        vo.setId(record.getId());
        vo.setAssetId(record.getAssetId());
        vo.setAssetCode(record.getAssetCode());
        vo.setAssetName(record.getAssetName());
        vo.setOperationType(record.getOperationType());
        vo.setOperationTypeName(getOperationTypeName(record.getOperationType()));
        vo.setOperatorId(record.getOperatorId());
        vo.setOperatorName(record.getOperatorName());
        vo.setFromUserId(record.getFromUserId());
        vo.setFromUserName(record.getFromUserName());
        vo.setToUserId(record.getToUserId());
        vo.setToUserName(record.getToUserName());
        vo.setReason(record.getReason());
        vo.setCost(record.getCost());
        vo.setResult(record.getResult());
        vo.setStatus(record.getStatus());
        vo.setStatusText(record.getStatus() == 0 ? "待处理" : "已完成");
        vo.setCreateTime(record.getCreateTime());
        vo.setUpdateTime(record.getUpdateTime());
        return vo;
    }

    private String getAssetTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "办公设备";
            case 2: return "办公家具";
            case 3: return "电子设备";
            case 4: return "车辆";
            case 5: return "其他";
            default: return "";
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) return "闲置";
        switch (status) {
            case 0: return "闲置";
            case 1: return "在用";
            case 2: return "维修中";
            case 3: return "报废";
            default: return "闲置";
        }
    }

    private String getOperationTypeName(Integer type) {
        if (type == null) return "";
        switch (type) {
            case 1: return "领用";
            case 2: return "归还";
            case 3: return "维修";
            case 4: return "报废";
            default: return "";
        }
    }
}
