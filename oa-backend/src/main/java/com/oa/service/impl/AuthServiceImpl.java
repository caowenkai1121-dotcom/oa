package com.oa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.dto.LoginDTO;
import com.oa.dto.RegisterDTO;
import com.oa.entity.SysDepartment;
import com.oa.entity.SysPermission;
import com.oa.entity.SysUser;
import com.oa.exception.BusinessException;
import com.oa.mapper.SysDepartmentMapper;
import com.oa.mapper.SysPermissionMapper;
import com.oa.mapper.SysUserMapper;
import com.oa.security.LoginUser;
import com.oa.service.AuthService;
import com.oa.service.SysPermissionService;
import com.oa.service.SysUserService;
import com.oa.utils.JwtUtils;
import com.oa.vo.LoginVO;
import com.oa.vo.MenuVO;
import com.oa.vo.OnlineUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String ONLINE_USER_KEY = "online:user:";
    private static final String ONLINE_USER_SET_KEY = "online:users";
    private static final long ONLINE_USER_EXPIRE = 24; // 24小时过期

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserService userService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SysDepartmentMapper deptMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 认证
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("用户名或密码错误: " + e.getMessage());
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        SysUser user = userMapper.selectById(loginUser.getUserId());

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }

        // 生成Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        // 构建返回信息
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setUserType(user.getUserType());
        vo.setDeptId(user.getDeptId());
        vo.setPermissions(loginUser.getPermissions());
        vo.setRoles(loginUser.getRoles());

        // 获取用户菜单
        List<MenuVO> menus = permissionService.getUserMenus(user.getId());
        vo.setMenus(menus);

        // 记录在线用户信息到Redis
        saveOnlineUser(user);

        // 获取部门名称
        if (user.getDeptId() != null) {
            SysDepartment dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }

        return vo;
    }

    /**
     * 保存在线用户信息到Redis
     */
    private void saveOnlineUser(SysUser user) {
        OnlineUserVO onlineUser = new OnlineUserVO();

        // 获取当前请求
        HttpServletRequest request = null;
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                request = attrs.getRequest();
            }
        } catch (Exception e) {
            // 忽略
        }
        onlineUser.setId(user.getId());
        onlineUser.setUsername(user.getUsername());
        onlineUser.setRealName(user.getRealName());
        onlineUser.setAvatar(user.getAvatar());
        onlineUser.setDeptId(user.getDeptId());

        // 获取部门名称
        if (user.getDeptId() != null) {
            SysDepartment dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                onlineUser.setDeptName(dept.getDeptName());
            }
        }

        // 获取IP和设备信息
        if (request != null) {
            String ip = getClientIp(request);
            onlineUser.setIpAddress(ip);
            onlineUser.setLocation(getLocationByIp(ip));

            // 解析User-Agent
            String userAgent = request.getHeader("User-Agent");
            if (userAgent != null) {
                parseUserAgent(userAgent, onlineUser);
            }
        }

        onlineUser.setLoginTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        onlineUser.setOnlineDuration(0);

        // Token过期时间（24小时后）
        onlineUser.setTokenExpireTime(LocalDateTime.now().plusHours(24)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // 保存到Redis
        redisTemplate.opsForValue().set(ONLINE_USER_KEY + user.getId(), onlineUser, ONLINE_USER_EXPIRE, TimeUnit.HOURS);
        redisTemplate.opsForSet().add(ONLINE_USER_SET_KEY, user.getId());
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Forwarded-For");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "未知";
    }

    private String getLocationByIp(String ip) {
        // 简单实现，实际可以调用IP地址库
        if (ip == null || "未知".equals(ip)) {
            return "未知";
        }
        if (ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("172.")) {
            return "内网";
        }
        if (ip.equals("127.0.0.1") || ip.equals("0:0:0:0:0:0:0:1")) {
            return "本地";
        }
        return "未知";
    }

    private void parseUserAgent(String userAgent, OnlineUserVO onlineUser) {
        // 简单解析浏览器
        if (userAgent.contains("Chrome")) {
            int start = userAgent.indexOf("Chrome");
            int end = userAgent.indexOf(" ", start);
            if (end > start) {
                onlineUser.setBrowser(userAgent.substring(start, end));
            } else {
                onlineUser.setBrowser("Chrome");
            }
        } else if (userAgent.contains("Firefox")) {
            onlineUser.setBrowser("Firefox");
        } else if (userAgent.contains("Safari")) {
            onlineUser.setBrowser("Safari");
        } else if (userAgent.contains("Edge")) {
            onlineUser.setBrowser("Edge");
        } else {
            onlineUser.setBrowser("未知");
        }

        // 简单解析操作系统
        if (userAgent.contains("Windows")) {
            if (userAgent.contains("Windows NT 10")) {
                onlineUser.setOs("Windows 10/11");
            } else if (userAgent.contains("Windows NT 6.3")) {
                onlineUser.setOs("Windows 8.1");
            } else if (userAgent.contains("Windows NT 6.2")) {
                onlineUser.setOs("Windows 8");
            } else if (userAgent.contains("Windows NT 6.1")) {
                onlineUser.setOs("Windows 7");
            } else {
                onlineUser.setOs("Windows");
            }
        } else if (userAgent.contains("Mac OS X")) {
            onlineUser.setOs("macOS");
        } else if (userAgent.contains("Linux")) {
            onlineUser.setOs("Linux");
        } else if (userAgent.contains("Android")) {
            onlineUser.setOs("Android");
        } else if (userAgent.contains("iPhone") || userAgent.contains("iPad")) {
            onlineUser.setOs("iOS");
        } else {
            onlineUser.setOs("未知");
        }

        // 判断设备类型
        if (userAgent.contains("Mobile") || userAgent.contains("Android") || userAgent.contains("iPhone")) {
            onlineUser.setDeviceType("mobile");
        } else {
            onlineUser.setDeviceType("pc");
        }

        onlineUser.setDeviceInfo(userAgent);
    }

    @Override
    public void register(RegisterDTO dto) {
        // 检查用户名是否存在
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(0); // 待审核
        user.setUserType(1); // 普通员工
        userMapper.insert(user);
    }

    @Override
    public LoginVO getUserInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 获取权限和角色
        Set<String> permissions = userMapper.selectPermissionsByUserId(userId);
        Set<String> roles = userMapper.selectRolesByUserId(userId);

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setUserType(user.getUserType());
        vo.setDeptId(user.getDeptId());
        vo.setPermissions(permissions);
        vo.setRoles(roles);

        // 获取部门名称
        if (user.getDeptId() != null) {
            SysDepartment dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }

        return vo;
    }

    @Override
    public LoginVO getMenus(Long userId) {
        List<MenuVO> menus = permissionService.getUserMenus(userId);
        LoginVO vo = new LoginVO();
        vo.setMenus(menus);
        return vo;
    }
}
