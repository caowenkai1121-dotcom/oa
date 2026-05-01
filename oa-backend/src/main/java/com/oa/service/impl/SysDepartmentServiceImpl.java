package com.oa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.dto.DeptDTO;
import com.oa.entity.SysDepartment;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.SysDepartmentMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.service.SysDepartmentService;
import com.oa.vo.DeptVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 */
@Service
public class SysDepartmentServiceImpl extends ServiceImpl<SysDepartmentMapper, SysDepartment> implements SysDepartmentService {

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public List<DeptVO> getDeptTree() {
        // 查询所有部门
        List<SysDepartment> depts = baseMapper.selectList(new LambdaQueryWrapper<SysDepartment>()
                .eq(SysDepartment::getDeleted, 0)
                .orderByAsc(SysDepartment::getSort));

        // 获取所有部门负责人
        List<Long> leaderIds = depts.stream()
                .filter(d -> d.getLeaderId() != null)
                .map(SysDepartment::getLeaderId)
                .collect(Collectors.toList());

        Map<Long, String> leaderMap = Map.of();
        if (!leaderIds.isEmpty()) {
            List<SysUser> leaders = userMapper.selectBatchIds(leaderIds);
            leaderMap = leaders.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
        }

        // 转换为VO
        Map<Long, String> finalLeaderMap = leaderMap;
        List<DeptVO> voList = depts.stream().map(dept -> {
            DeptVO vo = BeanUtil.copyProperties(dept, DeptVO.class);
            if (dept.getLeaderId() != null) {
                vo.setLeaderName(finalLeaderMap.get(dept.getLeaderId()));
            }
            return vo;
        }).collect(Collectors.toList());

        // 构建树形结构
        return buildTree(voList, 0L);
    }

    @Override
    public List<DeptVO> getDeptList() {
        // 查询所有部门
        List<SysDepartment> depts = baseMapper.selectList(new LambdaQueryWrapper<SysDepartment>()
                .eq(SysDepartment::getDeleted, 0)
                .orderByAsc(SysDepartment::getSort));

        // 获取所有部门负责人
        List<Long> leaderIds = depts.stream()
                .filter(d -> d.getLeaderId() != null)
                .map(SysDepartment::getLeaderId)
                .collect(Collectors.toList());

        Map<Long, String> leaderMap = Map.of();
        if (!leaderIds.isEmpty()) {
            List<SysUser> leaders = userMapper.selectBatchIds(leaderIds);
            leaderMap = leaders.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
        }

        // 转换为VO
        Map<Long, String> finalLeaderMap = leaderMap;
        return depts.stream().map(dept -> {
            DeptVO vo = BeanUtil.copyProperties(dept, DeptVO.class);
            if (dept.getLeaderId() != null) {
                vo.setLeaderName(finalLeaderMap.get(dept.getLeaderId()));
            }
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 构建树形结构
     */
    private List<DeptVO> buildTree(List<DeptVO> list, Long parentId) {
        List<DeptVO> tree = new ArrayList<>();
        for (DeptVO vo : list) {
            if (parentId.equals(vo.getParentId())) {
                vo.setChildren(buildTree(list, vo.getId()));
                tree.add(vo);
            }
        }
        return tree;
    }

    @Override
    public DeptVO getDeptById(Long id) {
        SysDepartment dept = baseMapper.selectById(id);
        if (dept == null || dept.getDeleted() == 1) {
            throw new BusinessException("部门不存在");
        }

        DeptVO vo = BeanUtil.copyProperties(dept, DeptVO.class);

        // 获取负责人名称
        if (dept.getLeaderId() != null) {
            SysUser leader = userMapper.selectById(dept.getLeaderId());
            if (leader != null) {
                vo.setLeaderName(leader.getRealName());
            }
        }

        return vo;
    }

    @Override
    public void addDept(DeptDTO dto) {
        SysDepartment dept = BeanUtil.copyProperties(dto, SysDepartment.class);
        dept.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        if (dto.getParentId() == null) {
            dept.setParentId(0L);
        }

        baseMapper.insert(dept);
    }

    @Override
    public void updateDept(DeptDTO dto) {
        SysDepartment dept = baseMapper.selectById(dto.getId());
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }

        // 不能把部门设为自己的子部门
        if (dto.getParentId() != null && dto.getParentId().equals(dto.getId())) {
            throw new BusinessException("不能将部门的上级设为自己");
        }

        BeanUtil.copyProperties(dto, dept);
        baseMapper.updateById(dept);
    }

    @Override
    public void deleteDept(Long id) {
        SysDepartment dept = baseMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }

        // 检查是否有子部门
        Long childCount = baseMapper.selectCount(new LambdaQueryWrapper<SysDepartment>()
                .eq(SysDepartment::getParentId, id)
                .eq(SysDepartment::getDeleted, 0));
        if (childCount > 0) {
            throw new BusinessException("该部门下有子部门，无法删除");
        }

        // 检查是否有员工
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, id)
                .eq(SysUser::getDeleted, 0));
        if (userCount > 0) {
            throw new BusinessException("该部门下有员工，无法删除");
        }

        // 使用 MyBatis-Plus 的 deleteById 方法进行逻辑删除
        baseMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysDepartment dept = baseMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }

        dept.setStatus(status);
        baseMapper.updateById(dept);
    }
}
