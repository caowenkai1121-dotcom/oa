package com.oa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.common.Result;
import com.oa.entity.OaFolder;
import com.oa.mapper.OaFolderMapper;
import com.oa.security.LoginUser;
import com.oa.utils.RequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件夹控制器
 */
@RestController
@RequestMapping("/folder")
public class OaFolderController {

    @Autowired
    private OaFolderMapper folderMapper;

    /**
     * 获取文件夹列表
     */
    @GetMapping("/list")
    public Result<List<OaFolder>> getList(@RequestParam(required = false) Long parentId) {
        LoginUser user = RequestUtils.getLoginUser();
        LambdaQueryWrapper<OaFolder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OaFolder::getDeleted, 0);
        if (parentId != null) {
            wrapper.eq(OaFolder::getParentId, parentId);
        } else {
            wrapper.eq(OaFolder::getParentId, 0);
        }
        wrapper.and(w -> w.eq(OaFolder::getOwnerId, user.getUserId()).or().eq(OaFolder::getIsPublic, 1));
        wrapper.orderByAsc(OaFolder::getSort);
        List<OaFolder> folders = folderMapper.selectList(wrapper);
        return Result.success(folders);
    }

    /**
     * 创建文件夹
     */
    @PostMapping
    public Result<OaFolder> create(@RequestBody OaFolder folder) {
        LoginUser user = RequestUtils.getLoginUser();
        folder.setOwnerId(user.getUserId());
        folder.setCreateTime(LocalDateTime.now());
        folder.setUpdateTime(LocalDateTime.now());
        folder.setDeleted(0);
        if (folder.getParentId() == null) {
            folder.setParentId(0L);
        }
        if (folder.getIsPublic() == null) {
            folder.setIsPublic(0);
        }
        if (folder.getSort() == null) {
            folder.setSort(0);
        }
        folderMapper.insert(folder);
        return Result.success("创建成功", folder);
    }

    /**
     * 删除文件夹
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        LoginUser user = RequestUtils.getLoginUser();
        OaFolder folder = folderMapper.selectById(id);
        if (folder == null) {
            return Result.error("文件夹不存在");
        }
        if (!folder.getOwnerId().equals(user.getUserId())) {
            return Result.error("无权删除此文件夹");
        }
        folder.setDeleted(1);
        folder.setUpdateTime(LocalDateTime.now());
        folderMapper.updateById(folder);
        return Result.success("删除成功");
    }
}
