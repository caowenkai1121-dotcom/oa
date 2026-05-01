package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.OaApplication;
import com.oa.dto.PageDTO;
import com.oa.dto.UserDTO;
import com.oa.entity.SysUser;
import com.oa.mapper.SysUserMapper;
import com.oa.vo.UserVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务测试
 */
@SpringBootTest(classes = OaApplication.class)
@Transactional
public class SysUserServiceTest {

    @Autowired
    private SysUserService userService;

    @Autowired
    private SysUserMapper userMapper;

    @Test
    @DisplayName("测试分页查询用户")
    void testPageList() {
        PageDTO dto = new PageDTO();
        dto.setPageNum(1);
        dto.setPageSize(10);
        Page<UserVO> page = userService.pageList(dto);

        assertNotNull(page, "Page should not be null");
        assertTrue(page.getTotal() >= 0, "Total should be >= 0");
        assertNotNull(page.getRecords(), "Records should not be null");
    }

    @Test
    @DisplayName("测试根据ID获取用户")
    void testGetUserById() {
        // 测试获取管理员用户
        UserVO user = userService.getUserById(1L);

        assertNotNull(user, "Admin user should exist");
        assertEquals("admin", user.getUsername(), "Username should be admin");
        assertEquals("系统管理员", user.getRealName(), "Real name should match");
    }

    @Test
    @DisplayName("测试新增用户")
    void testAddUser() {
        String username = "testuser_" + System.currentTimeMillis();
        UserDTO dto = new UserDTO();
        dto.setUsername(username);
        dto.setPassword("123456");
        dto.setRealName("测试用户");
        dto.setPhone("13800138001");
        dto.setEmail("test@example.com");
        dto.setGender(1);
        dto.setStatus(1);
        dto.setUserType(1);

        userService.addUser(dto);

        // 验证用户已创建
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser saved = userMapper.selectOne(wrapper);
        assertNotNull(saved, "User should be saved");
        assertEquals("测试用户", saved.getRealName(), "Real name should match");
    }

    @Test
    @DisplayName("测试更新用户")
    void testUpdateUser() {
        // 先创建用户
        String username = "updateuser_" + System.currentTimeMillis();
        UserDTO createDto = new UserDTO();
        createDto.setUsername(username);
        createDto.setPassword("123456");
        createDto.setRealName("更新前姓名");
        createDto.setPhone("13800138002");
        createDto.setStatus(1);
        createDto.setUserType(1);
        userService.addUser(createDto);

        // 获取创建的用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser saved = userMapper.selectOne(wrapper);
        assertNotNull(saved, "User should be created");

        // 更新用户
        UserDTO updateDto = new UserDTO();
        updateDto.setId(saved.getId());
        updateDto.setRealName("更新后姓名");
        updateDto.setPhone("13800138003");

        userService.updateUser(updateDto);

        // 验证更新
        SysUser updated = userMapper.selectById(saved.getId());
        assertEquals("更新后姓名", updated.getRealName(), "Real name should be updated");
        assertEquals("13800138003", updated.getPhone(), "Phone should be updated");
    }

    @Test
    @DisplayName("测试删除用户 - 验证删除操作执行成功")
    void testDeleteUser() {
        // 先创建用户 (userType=1 普通员工，可以删除)
        String username = "deleteuser_" + System.currentTimeMillis();
        UserDTO dto = new UserDTO();
        dto.setUsername(username);
        dto.setPassword("123456");
        dto.setRealName("待删除用户");
        dto.setStatus(1);
        dto.setUserType(1); // 非管理员，可以删除
        userService.addUser(dto);

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser saved = userMapper.selectOne(wrapper);
        assertNotNull(saved, "User should be created");
        Long userId = saved.getId();

        // 删除用户 - 不应该抛出异常
        assertDoesNotThrow(() -> userService.deleteUser(userId), "Delete should not throw exception");

        // 由于 MyBatis-Plus 一级缓存的存在，在同一事务中 selectById 可能返回缓存对象
        // 我们验证 list 方法不返回已删除的用户
        List<UserVO> userList = userService.getUserList();
        boolean found = userList.stream().anyMatch(u -> u.getId().equals(userId));
        assertFalse(found, "Deleted user should not appear in user list");
    }

    @Test
    @DisplayName("测试获取用户列表")
    void testGetUserList() {
        List<UserVO> list = userService.getUserList();

        assertNotNull(list, "List should not be null");
        assertFalse(list.isEmpty(), "List should not be empty");
    }

    @Test
    @DisplayName("测试更新用户状态")
    void testUpdateStatus() {
        // 先创建用户
        String username = "statususer_" + System.currentTimeMillis();
        UserDTO dto = new UserDTO();
        dto.setUsername(username);
        dto.setPassword("123456");
        dto.setRealName("状态测试用户");
        dto.setStatus(1);
        dto.setUserType(1);
        userService.addUser(dto);

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser saved = userMapper.selectOne(wrapper);
        assertNotNull(saved, "User should be created");

        // 更新状态为禁用
        userService.updateStatus(saved.getId(), 0);

        // 验证状态
        SysUser updated = userMapper.selectById(saved.getId());
        assertEquals(0, updated.getStatus(), "Status should be 0");
    }
}
