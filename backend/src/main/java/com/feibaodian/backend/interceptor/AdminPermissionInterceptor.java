package com.feibaodian.backend.interceptor;

import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@RequiredArgsConstructor
public class AdminPermissionInterceptor implements HandlerInterceptor {
    private final AdminUserRepository admins;
    private final JwtUtil jwt;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = String.valueOf(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        String method = request.getMethod();
        if ("OPTIONS".equals(method) || path.equals("/admin/account/login") || path.equals("/admin/account/register")) return true;
        boolean feedback = path.equals("/feedback/search") || path.matches("/feedback/[^/]+/(process|resolve|priority|close)")
                || (method.equals("DELETE") && path.equals("/feedback/{id}"));
        boolean protectedPath = path.contains("/admin/") || feedback
                || path.endsWith("/bookings/{bookingNumber}/confirm")
                || path.equals("/insurance/claims/{id}/status");
        String auth = request.getHeader("Authorization");
        String token = auth != null && auth.startsWith("Bearer ") ? auth.substring(7) : null;
        boolean adminToken;
        try {
            adminToken = token != null && jwt.isAdminToken(token);
        } catch (RuntimeException invalid) {
            adminToken = false;
        }
        if (!protectedPath && !adminToken) return true;
        if (!adminToken) {
            response.sendError(token == null || jwt.isTokenExpired(token) ? 401 : 403);
            return false;
        }
        AdminUser admin = admins.findById(jwt.getUserIdFromToken(token)).orElse(null);
        if (admin == null || admin.getStatus() != AdminUser.Status.ACTIVE) {
            response.sendError(401);
            return false;
        }
        if (allowed(admin.getRole(), path, method)) return true;
        response.sendError(403);
        return false;
    }

    static boolean allowed(AdminUser.Role role, String path, String method) {
        if (path.equals("/admin/account/me") || path.equals("/auth/logout")) return true;
        if (path.startsWith("/admin/account/")) return role == AdminUser.Role.SUPER_ADMIN;
        switch (role) {
            case SUPER_ADMIN:
            case ADMIN:
                return true;
            case CUSTOMER_SERVICE:
                return path.startsWith("/feedback/admin/") || path.equals("/feedback/search")
                        || path.equals("/feedback/{id}") || path.matches("/feedback/[^/]+/(process|resolve|priority|close)");
            case TOWN_CULTURE:
                return path.startsWith("/admin/industry")
                        || (method.equals("GET") && path.equals("/industry/machines"))
                        || (method.equals("POST") && path.equals("/admin/upload/image"));
            case GOVERNMENT_SERVICE:
                return path.startsWith("/admin/government-directory") || path.startsWith("/admin/investment/")
                        || (method.equals("GET") && path.equals("/home/government-directory"))
                        || (method.equals("POST") && path.equals("/admin/upload/image"));
            default:
                return false;
        }
    }
}
