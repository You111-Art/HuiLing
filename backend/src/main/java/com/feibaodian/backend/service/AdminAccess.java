package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class AdminAccess {
    private final JwtUtil jwtUtil;
    private final AdminUserRepository admins;

    public AdminUser requireActive(String authorization, Long userId) {
        if (authorization == null || !authorization.startsWith("Bearer ") || !jwtUtil.isAdminToken(authorization.substring(7))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "没有管理权限");
        }
        return admins.findById(userId)
                .filter(admin -> admin.getStatus() == AdminUser.Status.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "没有管理权限"));
    }
}
