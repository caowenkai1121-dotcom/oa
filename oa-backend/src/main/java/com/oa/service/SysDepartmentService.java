package com.oa.service;

import com.oa.dto.DeptDTO;
import com.oa.entity.SysDepartment;
import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.vo.DeptVO;

import java.util.List;

/**
 * 部门服务接口
 */
public interface SysDepartmentService extends IService<SysDepartment> {

    /**
     * 获取部门树
     */
    List<DeptVO> getDeptTree();

    /**
     * 获取部门列表（扁平列表）
     */
    List<DeptVO> getDeptList();

    /**
     * 根据ID获取部门
     */
    DeptVO getDeptById(Long id);

    /**
     * 新增部门
     */
    void addDept(DeptDTO dto);

    /**
     * 更新部门
     */
    void updateDept(DeptDTO dto);

    /**
     * 删除部门
     */
    void deleteDept(Long id);

    /**
     * 更新状态
     */
    void updateStatus(Long id, Integer status);
}
