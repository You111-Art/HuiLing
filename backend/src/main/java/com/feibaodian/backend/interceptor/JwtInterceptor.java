package com.feibaodian.backend.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 处理OPTIONS请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        try {
            // 获取token
            String token = getTokenFromRequest(request);
            
            if (!StringUtils.hasText(token)) {
                return handleUnauthorized(response, "缺少访问令牌");
            }
            
            // 验证token
            if (jwtUtil.isTokenExpired(token)) {
                return handleUnauthorized(response, "访问令牌已过期");
            }
            
            // 获取用户信息并设置到请求属性中
            Long userId = jwtUtil.getUserIdFromToken(token);
            String openid = jwtUtil.getOpenidFromToken(token);
            
            request.setAttribute("userId", userId);
            request.setAttribute("openid", openid);
            
            log.debug("JWT验证成功，用户ID: {}, openid: {}", userId, openid);
            return true;
            
        } catch (Exception e) {
            log.warn("JWT验证失败: {}", e.getMessage());
            return handleUnauthorized(response, "访问令牌无效");
        }
    }
    
    /**
     * 从请求中获取token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    
    /**
     * 处理未授权请求
     */
    private boolean handleUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        
        ApiResponse<Object> apiResponse = ApiResponse.error(message);
        String jsonResponse = objectMapper.writeValueAsString(apiResponse);
        
        response.getWriter().write(jsonResponse);
        return false;
    }
}
