package com.oa.security;

import com.oa.utils.JwtUtils;
import com.oa.utils.RequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT认证过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String ONLINE_USER_KEY = "online:user:";
    private static final String ONLINE_USER_SET_KEY = "online:users";

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.header}")
    private String tokenHeader;

    @Value("${jwt.prefix}")
    private String tokenPrefix;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = null;

        // 1. 优先从Header获取Token
        String authHeader = request.getHeader(tokenHeader);
        if (StringUtils.hasText(authHeader) && authHeader.startsWith(tokenPrefix)) {
            token = authHeader.substring(tokenPrefix.length()).trim();
        }

        // 2. 如果Header中没有，尝试从URL参数获取（用于文件预览/下载）
        if (!StringUtils.hasText(token)) {
            token = request.getParameter("token");
        }

        // 验证Token
        if (StringUtils.hasText(token) && jwtUtils.validateToken(token)) {
            Long userId = jwtUtils.getUserIdFromToken(token);
            String username = jwtUtils.getUsernameFromToken(token);

            // 检查用户是否被强制下线（不在在线用户集合中）
            if (userId != null && !isUserOnline(userId)) {
                // 用户已被强制下线，拒绝请求
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"code\":401,\"message\":\"您已被强制下线，请重新登录\"}");
                return;
            }

            if (StringUtils.hasText(username) && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 加载用户信息
                LoginUser loginUser = (LoginUser) userDetailsService.loadUserByUsername(username);

                if (loginUser != null && loginUser.isEnabled()) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 检查用户是否在线
     */
    private boolean isUserOnline(Long userId) {
        if (userId == null) {
            return false;
        }
        // 检查用户是否在在线用户集合中
        Boolean isMember = redisTemplate.opsForSet().isMember(ONLINE_USER_SET_KEY, userId);
        return Boolean.TRUE.equals(isMember);
    }
}
