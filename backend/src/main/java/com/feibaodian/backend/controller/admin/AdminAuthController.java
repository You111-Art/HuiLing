package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.LoginResponse;
import com.feibaodian.backend.entity.User;
import com.feibaodian.backend.repository.UserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 管理员认证与用户管理接口
 *
 * 6.1 POST /admin/auth/login  — 管理员登录（手机号 + 图形验证码，复用现有 User 表，level >= 9 或白名单手机号）
 * 6.4 GET  /admin/users       — 用户分页列表
 * 6.4 PUT  /admin/users/{id}/status — 切换用户状态
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    /** 管理员手机号白名单，逗号分隔，从 application.yml 读取 */
    @Value("${app.admin.phones:}")
    private String adminPhones;

    /** 管理员最低 level 阈值 */
    @Value("${app.admin.min-level:9}")
    private int adminMinLevel;

    // ==================== 6.1 管理员登录 ====================

    @Data
    public static class AdminLoginRequest {
        @NotBlank(message = "手机号不能为空")
        private String phone;
        /** 图形验证码（前端已校验，后端不再二次验证，保留字段供后续扩展） */
        private String captcha;
    }

    /**
     * 管理员登录
     * POST /admin/auth/login
     *
     * 鉴权规则：
     *   1. 用户必须存在（已在小程序注册过）
     *   2. 用户 level >= adminMinLevel（默认 9）OR 手机号在 adminPhones 白名单中
     *   3. 用户 status = 1（未被禁用）
     */
    @PostMapping("/auth/login")
    public ApiResponse<LoginResponse> adminLogin(@Valid @RequestBody AdminLoginRequest request) {
        log.info("管理员登录请求: phone={}", request.getPhone());

        User user = userRepository.findByPhone(request.getPhone())
                .orElse(null);

        if (user == null) {
            log.warn("管理员登录失败：用户不存在, phone={}", request.getPhone());
            return ApiResponse.error("账号不存在，请先通过小程序注册");
        }

        if (user.getStatus() == null || user.getStatus() != 1) {
            log.warn("管理员登录失败：账号已禁用, phone={}", request.getPhone());
            return ApiResponse.error("账号已被禁用，请联系超级管理员");
        }

        if (!isAdminUser(user)) {
            log.warn("管理员登录失败：权限不足, phone={}, level={}", request.getPhone(), user.getLevel());
            return ApiResponse.error("权限不足，该账号无管理员权限");
        }

        // 更新登录信息
        user.setLastLoginAt(LocalDateTime.now());
        user.setLoginCount(user.getLoginCount() == null ? 1 : user.getLoginCount() + 1);
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId());
        LoginResponse response = LoginResponse.builder()
                .token(token)
                .userInfo(LoginResponse.UserInfo.fromUser(user))
                .build();

        log.info("管理员登录成功: userId={}, phone={}", user.getId(), user.getPhone());
        return ApiResponse.success("登录成功", response);
    }

    private boolean isAdminUser(User user) {
        // 检查 level
        if (user.getLevel() != null && user.getLevel() >= adminMinLevel) {
            return true;
        }
        // 检查白名单
        if (adminPhones != null && !adminPhones.trim().isEmpty()) {
            List<String> whitelist = Arrays.asList(adminPhones.split(","));
            return whitelist.stream().map(String::trim).anyMatch(p -> p.equals(user.getPhone()));
        }
        return false;
    }

    // ==================== 6.4 用户管理 ====================

    /**
     * 用户分页列表
     * GET /admin/users?keyword=&status=&page=0&size=10&sortBy=createdAt&sortDir=desc
     */
    @GetMapping("/users")
    public ApiResponse<Page<User>> listUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            PageRequest pageable = PageRequest.of(page, size, sort);

            Page<User> users;
            if (keyword != null && !keyword.trim().isEmpty()) {
                users = userRepository.searchUsers(keyword, status, pageable);
            } else if (status != null) {
                users = userRepository.findByStatusPaged(status, pageable);
            } else {
                users = userRepository.findAll(pageable);
            }
            return ApiResponse.success(users);
        } catch (Exception e) {
            log.error("获取用户列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取用户列表失败: " + e.getMessage());
        }
    }

    /**
     * 切换用户状态（启用/禁用）
     * PUT /admin/users/{id}/status?status=0
     */
    @PutMapping("/users/{id}/status")
    public ApiResponse<User> updateUserStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        try {
            if (status != 0 && status != 1) {
                return ApiResponse.error("status 只能为 0（禁用）或 1（启用）");
            }
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            user.setStatus(status);
            userRepository.save(user);
            log.info("用户状态已更新: userId={}, status={}", id, status);
            return ApiResponse.success("状态更新成功", user);
        } catch (Exception e) {
            log.error("更新用户状态失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }
}
