package com.prs.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 需要强制认证的路径前缀
     * 其他路径为可选认证（有 token 则解析，无 token 不阻拦）
     */
    private static final Set<String> AUTH_REQUIRED_PREFIXES = Set.of(
            "/api/admin/",
            "/api/favorites",
            "/api/auth/info",
            "/api/auth/interests"
    );

    private static final Set<String> AUTH_REQUIRED_METHODS = Set.of(
            "POST", "PUT", "DELETE"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        boolean hasValidToken = false;

        // 尝试解析 token
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtils.validateToken(token)) {
                request.setAttribute("userId", jwtUtils.getUserId(token));
                request.setAttribute("username", jwtUtils.getUsername(token));
                request.setAttribute("role", jwtUtils.getRole(token));
                hasValidToken = true;
            }
        }

        // 检查是否需要强制认证
        String uri = request.getRequestURI();
        String method = request.getMethod();

        boolean requireAuth = false;

        // 管理员路径、收藏路径、用户信息路径需要认证
        for (String prefix : AUTH_REQUIRED_PREFIXES) {
            if (uri.startsWith(prefix)) {
                requireAuth = true;
                break;
            }
        }

        // 资源和评分的写操作需要认证
        if ((uri.startsWith("/api/resources") || uri.startsWith("/api/ratings"))
                && AUTH_REQUIRED_METHODS.contains(method)) {
            requireAuth = true;
        }

        // 文件上传 POST 需要认证，GET 下载不需要
        if (uri.startsWith("/api/files") && AUTH_REQUIRED_METHODS.contains(method)) {
            requireAuth = true;
        }

        if (requireAuth && !hasValidToken) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            Result<?> result = Result.error(401, "未登录或token已过期");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }

        return true;
    }
}
