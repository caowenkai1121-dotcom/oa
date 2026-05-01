package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.PageDTO;
import com.oa.dto.RoleDTO;
import com.oa.entity.SysRole;
import com.oa.mapper.SysRoleMapper;
import com.oa.vo.RoleVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 角色服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class SysRoleServiceTest {

    @Autowired
    private SysRoleService roleService;

    @Autowired
    private SysRoleMapper roleMapper;

    @Test
    @DisplayName("测试分页查询角色")
    void testPageList() {
        PageDTO dto = new PageDTO();
        dto.setPageNum(1);
        dto.setPageSize(10);

        Page<RoleVO> page = roleService.pageList(dto);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(page.getRecords(), "Records should not be null");
    }

    @Test
    @DisplayName("测试获取所有角色")
    void testListAll() {
        List<RoleVO> list = roleService.listAll();

        assertNotNull(list, "List should not be null");
        assertFalse(list.isEmpty(), "Should have default roles");
    }

    @Test
    @DisplayName("测试根据ID获取角色")
    void testGetRoleById() {
        // 测试获取超级管理员角色
        RoleVO role = roleService.getRoleById(1L);

        assertNotNull(role, "Super admin role should exist");
        assertEquals("超级管理员", role.getRoleName(), "Role name should match");
        assertEquals("SUPER_ADMIN", role.getRoleCode(), "Role code should match");
    }

    @Test
    @DisplayName("测试新增角色")
    void testAddRole() {
        String roleCode = "TEST_ROLE_" + System.currentTimeMillis();
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("测试角色_" + System.currentTimeMillis());
        dto.setRoleCode(roleCode);
        dto.setDescription("用于测试的角色");
        dto.setStatus(1);
        dto.setSort(100);

        roleService.addRole(dto);

        // 验证角色已创建
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleCode);
        SysRole saved = roleMapper.selectOne(wrapper);
        assertNotNull(saved, "Role should be saved");
        assertEquals(dto.getRoleName(), saved.getRoleName(), "Role name should match");
    }

    @Test
    @DisplayName("测试更新角色")
    void testUpdateRole() {
        // 先创建角色
        String roleCode = "UPDATE_ROLE_" + System.currentTimeMillis();
        RoleDTO createDto = new RoleDTO();
        createDto.setRoleName("更新前角色_" + System.currentTimeMillis());
        createDto.setRoleCode(roleCode);
        createDto.setDescription("更新前描述");
        createDto.setStatus(1);
        roleService.addRole(createDto);

        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleCode);
        SysRole saved = roleMapper.selectOne(wrapper);
        assertNotNull(saved, "Role should be created");

        // 更新角色
        RoleDTO updateDto = new RoleDTO();
        updateDto.setId(saved.getId());
        updateDto.setRoleName("更新后角色");
        updateDto.setRoleCode(saved.getRoleCode());
        updateDto.setDescription("更新后描述");

        roleService.updateRole(updateDto);

        // 验证更新
        SysRole updated = roleMapper.selectById(saved.getId());
        assertEquals("更新后角色", updated.getRoleName(), "Role name should be updated");
        assertEquals("更新后描述", updated.getDescription(), "Description should be updated");
    }

    @Test
    @DisplayName("测试删除角色 - 验证删除操作执行成功")
    void testDeleteRole() {
        // 先创建角色
        String roleCode = "DELETE_ROLE_" + System.currentTimeMillis();
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("待删除角色_" + System.currentTimeMillis());
        dto.setRoleCode(roleCode);
        dto.setStatus(1);
        roleService.addRole(dto);

        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleCode);
        SysRole saved = roleMapper.selectOne(wrapper);
        assertNotNull(saved, "Role should be created");
        Long roleId = saved.getId();

        // 删除角色 - 不应该抛出异常
        assertDoesNotThrow(() -> roleService.deleteRole(roleId), "Delete should not throw exception");

        // 验证角色不在列表中
        List<RoleVO> roleList = roleService.listAll();
        boolean found = roleList.stream().anyMatch(r -> r.getId().equals(roleId));
        assertFalse(found, "Deleted role should not appear in role list");
    }

    @Test
    @DisplayName("测试更新角色状态")
    void testUpdateStatus() {
        // 先创建角色
        String roleCode = "STATUS_ROLE_" + System.currentTimeMillis();
        RoleDTO dto = new RoleDTO();
        dto.setRoleName("状态测试角色_" + System.currentTimeMillis());
        dto.setRoleCode(roleCode);
        dto.setStatus(1);
        roleService.addRole(dto);

        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleCode);
        SysRole saved = roleMapper.selectOne(wrapper);
        assertNotNull(saved, "Role should be created");

        // 更新状态为禁用
        roleService.updateStatus(saved.getId(), 0);

        // 验证状态
        SysRole updated = roleMapper.selectById(saved.getId());
        assertEquals(0, updated.getStatus(), "Status should be 0");
    }
}
