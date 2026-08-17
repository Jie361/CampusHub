package org.example.backend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.backend.common.result.CodeEnum;
import org.example.backend.common.result.Result;
import org.example.backend.entity.UserRole;
import org.example.backend.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(final JwtUtil jwtUtil, final ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isPublicEndpoint(request)) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeUnauthorized(response);
            return false;
        }
        try {
            String token = authorization.substring(7);
            Integer userId = jwtUtil.parseUserId(token);
            UserRole role = jwtUtil.parseRole(token);
            LoginUserContext.set(new LoginUserContext.LoginUser(userId, role));
            return true;
        } catch (RuntimeException exception) {
            writeUnauthorized(response);
            return false;
        }
    }

    private boolean isPublicEndpoint(final HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        if ("/error".equals(path)) {
            return true;
        }
        if ("POST".equalsIgnoreCase(method)
                && ("/auth/register".equals(path)
                || "/auth/login".equals(path)
                || "/api/user/register".equals(path)
                || "/api/user/login".equals(path))) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method)) {
            return isFrontendEndpoint(path)
                    || "/tasks".equals(path)
                    || path.matches("/tasks/\\d+")
                    || "/api/task/list".equals(path)
                    || path.matches("/api/task/detail/\\d+");
        }
        return false;
    }

    private boolean isFrontendEndpoint(final String path) {
        return "/".equals(path)
                || "/index.html".equals(path)
                || "/favicon.svg".equals(path)
                || "/icons.svg".equals(path)
                || path.startsWith("/assets/")
                || "/login".equals(path)
                || "/register".equals(path)
                || "/profile".equals(path)
                || "/notification".equals(path)
                || path.startsWith("/demand/")
                || path.startsWith("/order/")
                || path.startsWith("/review/");
    }

    @Override
    public void afterCompletion(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final Object handler,
            final Exception exception) {
        LoginUserContext.clear();
    }

    private void writeUnauthorized(final HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(CodeEnum.UNAUTHORIZED)));
    }
}
