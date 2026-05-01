package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.OaApplication;
import com.oa.dto.DeptDTO;
import com.oa.entity.SysDepartment;
import com.oa.mapper.SysDepartmentMapper;
import com.oa.vo.DeptVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 部门服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class SysDepartmentServiceTest {

    @Autowired
    private SysDepartmentService departmentService;

    @Autowired
    private SysDepartmentMapper departmentMapper;

    @Test
    @DisplayName("测试获取部门树")
    void testGetDeptTree() {
        List<DeptVO> tree = departmentService.getDeptTree();

        assertNotNull(tree, "Tree should not be null");
        assertFalse(tree.isEmpty(), "Should have default departments");
    }

    @Test
    @DisplayName("测试获取部门列表")
    void testGetDeptList() {
        List<DeptVO> list = departmentService.getDeptList();

        assertNotNull(list, "List should not be null");
        assertFalse(list.isEmpty(), "Should have default departments");
    }

    @Test
    @DisplayName("测试根据ID获取部门")
    void testGetDeptById() {
        // 测试获取总公司
        DeptVO dept = departmentService.getDeptById(1L);

        assertNotNull(dept, "Department should exist");
        assertEquals("总公司", dept.getDeptName(), "Dept name should match");
    }

    @Test
    @DisplayName("测试新增部门")
    void testAddDept() {
        String deptName = "测试部门_" + System.currentTimeMillis();
        DeptDTO dto = new DeptDTO();
        dto.setParentId(1L);
        dto.setDeptName(deptName);
        dto.setDeptCode("TEST_" + System.currentTimeMillis());
        dto.setStatus(1);
        dto.setSort(100);

        departmentService.addDept(dto);

        // 验证部门已创建 - 通过名称查询
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDepartment::getDeptName, deptName);
        SysDepartment saved = departmentMapper.selectOne(wrapper);
        assertNotNull(saved, "Department should be saved");
        assertEquals(deptName, saved.getDeptName(), "Dept name should match");
    }

    @Test
    @DisplayName("测试更新部门")
    void testUpdateDept() {
        // 先创建部门
        String deptName = "更新前部门_" + System.currentTimeMillis();
        DeptDTO createDto = new DeptDTO();
        createDto.setParentId(1L);
        createDto.setDeptName(deptName);
        createDto.setDeptCode("UPDATE_" + System.currentTimeMillis());
        createDto.setStatus(1);
        departmentService.addDept(createDto);

        // 查询创建的部门
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDepartment::getDeptName, deptName);
        SysDepartment saved = departmentMapper.selectOne(wrapper);
        assertNotNull(saved, "Department should be created");

        // 更新部门
        DeptDTO updateDto = new DeptDTO();
        updateDto.setId(saved.getId());
        updateDto.setDeptName("更新后部门");
        updateDto.setDeptCode(saved.getDeptCode());
        updateDto.setParentId(saved.getParentId());
        departmentService.updateDept(updateDto);

        // 验证更新
        SysDepartment updated = departmentMapper.selectById(saved.getId());
        assertEquals("更新后部门", updated.getDeptName(), "Dept name should be updated");
    }

    @Test
    @DisplayName("测试删除部门 - 验证删除操作执行成功")
    void testDeleteDept() {
        // 先创建部门
        String deptName = "待删除部门_" + System.currentTimeMillis();
        DeptDTO dto = new DeptDTO();
        dto.setParentId(1L);
        dto.setDeptName(deptName);
        dto.setDeptCode("DELETE_" + System.currentTimeMillis());
        dto.setStatus(1);
        departmentService.addDept(dto);

        // 查询创建的部门
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDepartment::getDeptName, deptName);
        SysDepartment saved = departmentMapper.selectOne(wrapper);
        assertNotNull(saved, "Department should be created");
        Long deptId = saved.getId();

        // 删除部门 - 不应该抛出异常
        assertDoesNotThrow(() -> departmentService.deleteDept(deptId), "Delete should not throw exception");

        // 验证部门不在列表中
        List<DeptVO> deptList = departmentService.getDeptList();
        boolean found = deptList.stream().anyMatch(d -> d.getId().equals(deptId));
        assertFalse(found, "Deleted department should not appear in department list");
    }

    @Test
    @DisplayName("测试更新部门状态")
    void testUpdateStatus() {
        // 先创建部门
        String deptName = "状态测试部门_" + System.currentTimeMillis();
        DeptDTO dto = new DeptDTO();
        dto.setParentId(1L);
        dto.setDeptName(deptName);
        dto.setDeptCode("STATUS_" + System.currentTimeMillis());
        dto.setStatus(1);
        departmentService.addDept(dto);

        // 查询创建的部门
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDepartment::getDeptName, deptName);
        SysDepartment saved = departmentMapper.selectOne(wrapper);
        assertNotNull(saved, "Department should be created");

        // 更新状态为禁用
        departmentService.updateStatus(saved.getId(), 0);

        // 验证状态
        SysDepartment updated = departmentMapper.selectById(saved.getId());
        assertEquals(0, updated.getStatus(), "Status should be 0");
    }
}
