package com.mental.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 从 Authorization: Bearer &lt;token&gt; 解析 JWT，将 userId 写入 {@link UserContext}
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final String HEADER_AUTH = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final ObjectMapper objectMapper;

    public JwtInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader(HEADER_AUTH);
        if (header == null || !header.startsWith(PREFIX)) {
            writeUnauthorized(response, "缺少或格式错误的 Authorization 头");
            return false;
        }

        String token = header.substring(PREFIX.length()).trim();
        if (token.isEmpty()) {
            writeUnauthorized(response, "token 为空");
            return false;
        }

        try {
            Claims claims = JwtUtil.parseToken(token);
            Object uid = claims.get("userId");
            if (uid == null) {
                writeUnauthorized(response, "token 中缺少 userId");
                return false;
            }
            Long userId = uid instanceof Number ? ((Number) uid).longValue() : Long.parseLong(uid.toString());
            UserContext.setUserId(userId);

            // 提取角色信息
            Object roleObj = claims.get("role");
            String role = roleObj instanceof String ? (String) roleObj : "student";
            UserContext.setRole(role);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            writeUnauthorized(response, "token 无效或已过期");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String body = objectMapper.writeValueAsString(Result.error(401, message));
        response.getWriter().write(body);
    }
}
