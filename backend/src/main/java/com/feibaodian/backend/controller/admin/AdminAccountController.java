package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;

/**
 * 管理员账号体系（独立于小程序用户）
 *
 * POST /admin/account/register   — 申请注册（状态 PENDING，等待超级管理员审批）
 * POST /admin/account/login      — 管理员登录（仅 ACTIVE 状态可登录）
 * GET  /admin/account/list       — 超级管理员查看所有管理员（需 SUPER_ADMIN）
 * PUT  /admin/account/{id}/approve — 超级管理员审批通过
 * PUT  /admin/account/{id}/reject  — 超级管理员拒绝/禁用
 * GET  /admin/account/me         — 获取当前管理员信息
 */
@Slf4j
@RestController
@RequestMapping("/admin/account")
@RequiredArgsConstructor
public class AdminAccountController {

    private final AdminUserRepository adminUserRepository;
    private final JwtUtil jwtUtil;

    private static final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwords =
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(12);

    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> invalidRequest() {
        return ApiResponse.error("请求字段或格式不正确");
    }

    // ==================== DTO ====================

    @lombok.Getter
    @lombok.Setter
    public static class RegisterRequest extends LoginRequest {
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        private String phone;
        @NotBlank(message = "昵称不能为空")
        private String nickname;
        private String realName;
    }

    @Data
    public static class LoginRequest {
        @NotBlank
        @Pattern(regexp = "[a-zA-Z0-9_.-]{3,50}", message = "账号名须为3至50位字母、数字、点、下划线或短横线")
        private String username;
        @NotBlank
        @javax.validation.constraints.Size(min = 8, max = 64, message = "密码须为8至64个字符")
        @lombok.ToString.Exclude
        private String password;
    }

    @Data
    public static class LoginResponse {
        private String token;
        private AdminUserInfo adminInfo;
    }

    @Data
    public static class AdminUserInfo {
        private Long id;
        private String username;
        private String phone;
        private String nickname;
        private String realName;
        private String avatar;
        private String role;
        private String status;
        private LocalDateTime lastLoginAt;
        private Integer loginCount;
        private LocalDateTime createdAt;

        public static AdminUserInfo from(AdminUser a) {
            AdminUserInfo info = new AdminUserInfo();
            info.setUsername(a.getUsername());
            info.setId(a.getId());
            info.setPhone(a.getPhone());
            info.setNickname(a.getNickname());
            info.setRealName(a.getRealName());
            info.setAvatar(a.getAvatar());
            info.setRole(a.getRole().name());
            info.setStatus(a.getStatus().name());
            info.setLastLoginAt(a.getLastLoginAt());
            info.setLoginCount(a.getLoginCount());
            info.setCreatedAt(a.getCreatedAt());
            return info;
        }
    }

    // ==================== 注册申请 ====================

    /**
     * 申请注册管理员账号
     * POST /admin/account/register
     * 注册后状态为 PENDING，需超级管理员审批后才能登录
     */
    @PostMapping("/register")
    public ApiResponse<AdminUserInfo> register(@Valid @RequestBody RegisterRequest request) {
        try {
            if (adminUserRepository.existsByPhone(request.getPhone())) {
                return ApiResponse.error("该手机号已注册，请直接登录或联系管理员");
            }

            AdminUser admin = new AdminUser();
            if (adminUserRepository.findByUsername(request.getUsername()).isPresent()) {
                return ApiResponse.error("账号名已使用");
            }
            if (request.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                return ApiResponse.error("密码最长为72个UTF-8字节");
            }
            admin.setUsername(request.getUsername());
            admin.setPasswordHash(passwords.encode(request.getPassword()));
            admin.setPhone(request.getPhone());
            admin.setNickname(request.getNickname());
            admin.setRealName(request.getRealName());
            admin.setRole(AdminUser.Role.ADMIN);
            admin.setStatus(AdminUser.Status.PENDING);

            AdminUser saved = adminUserRepository.save(admin);
            log.info("管理员注册申请: phone={}, nickname={}", request.getPhone(), request.getNickname());
            return ApiResponse.success("注册申请已提交，请等待超级管理员审批后再登录", AdminUserInfo.from(saved));
        } catch (Exception e) {
            log.error("管理员注册失败: {}", e.getMessage(), e);
            return ApiResponse.error("注册失败，请检查账号名及手机号是否已使用");
        }
    }

    // ==================== 登录 ====================

    /**
     * 管理员登录（账号名和密码）
     * POST /admin/account/login
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            AdminUser admin = adminUserRepository.findByUsername(request.getUsername())
                    .orElse(null);

            if (admin == null || admin.getPasswordHash() == null || request.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72 || !passwords.matches(request.getPassword(), admin.getPasswordHash())) {
                return ApiResponse.error("账号名或密码错误");
            }

            if (admin.getStatus() == AdminUser.Status.PENDING) {
                return ApiResponse.error("账号待审批，请联系超级管理员开通权限");
            }

            if (admin.getStatus() == AdminUser.Status.DISABLED) {
                return ApiResponse.error("账号已被禁用，请联系超级管理员");
            }

            // 更新登录信息
            admin.setLastLoginAt(LocalDateTime.now());
            admin.setLoginCount(admin.getLoginCount() == null ? 1 : admin.getLoginCount() + 1);
            adminUserRepository.save(admin);

            // 生成 JWT（复用现有 JwtUtil，userId 用管理员 ID）
            String token = jwtUtil.generateAdminToken(admin.getId());

            LoginResponse resp = new LoginResponse();
            resp.setToken(token);
            resp.setAdminInfo(AdminUserInfo.from(admin));

            log.info("管理员登录成功: id={}, phone={}", admin.getId(), admin.getPhone());
            return ApiResponse.success("登录成功", resp);
        } catch (Exception e) {
            log.error("管理员登录失败: {}", e.getMessage(), e);
            return ApiResponse.error("登录失败: " + e.getMessage());
        }
    }

    // ==================== 当前管理员信息 ====================

    @GetMapping("/me")
    public ApiResponse<AdminUserInfo> me(HttpServletRequest request) {
        try {
            Long adminId = getAdminId(request);
            AdminUser admin = adminUserRepository.findById(adminId)
                    .orElseThrow(() -> new RuntimeException("管理员不存在"));
            return ApiResponse.success(AdminUserInfo.from(admin));
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // ==================== 超级管理员：管理员列表与审批 ====================

    /**
     * 查看所有管理员列表（需超级管理员权限）
     * GET /admin/account/list?keyword=&status=PENDING&page=0&size=10
     */
    @GetMapping("/list")
    public ApiResponse<Page<AdminUserInfo>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            requireSuperAdmin(request);
            PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<AdminUser> result = adminUserRepository.search(keyword, status, pageable);
            return ApiResponse.success(result.map(AdminUserInfo::from));
        } catch (Exception e) {
            log.error("查询管理员列表失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 审批通过（PENDING → ACTIVE）
     * PUT /admin/account/{id}/approve
     */
    @PutMapping("/{id}/approve")
    public ApiResponse<AdminUserInfo> approve(@PathVariable Long id, HttpServletRequest request) {
        try {
            requireSuperAdmin(request);
            AdminUser admin = adminUserRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("管理员不存在"));
            admin.setStatus(AdminUser.Status.ACTIVE);
            adminUserRepository.save(admin);
            log.info("管理员审批通过: id={}, phone={}", id, admin.getPhone());
            return ApiResponse.success("审批通过", AdminUserInfo.from(admin));
        } catch (Exception e) {
            log.error("审批失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 拒绝/禁用（→ DISABLED）
     * PUT /admin/account/{id}/reject
     */
    @PutMapping("/{id}/reject")
    public ApiResponse<AdminUserInfo> reject(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "审批拒绝") String remark,
            HttpServletRequest request) {
        try {
            requireSuperAdmin(request);
            AdminUser admin = adminUserRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("管理员不存在"));
            if (id.equals(getAdminId(request))) return ApiResponse.error("不能禁用自己的账号");
            admin.setStatus(AdminUser.Status.DISABLED);
            admin.setRemark(remark);
            adminUserRepository.save(admin);
            log.info("管理员审批拒绝: id={}, phone={}", id, admin.getPhone());
            return ApiResponse.success("已拒绝", AdminUserInfo.from(admin));
        } catch (Exception e) {
            log.error("拒绝失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/role")
    public ApiResponse<AdminUserInfo> changeRole(@PathVariable Long id, @RequestParam AdminUser.Role role,
                                                 HttpServletRequest request) {
        requireSuperAdmin(request);
        if (id.equals(getAdminId(request)) || role == AdminUser.Role.READONLY) {
            return ApiResponse.error("无法分配此角色或修改自己的角色");
        }
        AdminUser admin = adminUserRepository.findById(id).orElseThrow();
        admin.setRole(role);
        return ApiResponse.success(AdminUserInfo.from(adminUserRepository.save(admin)));
    }

    // ==================== 工具方法 ====================

    private Long getAdminId(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) throw new RuntimeException("未登录");
        return jwtUtil.getUserIdFromToken(auth.substring(7));
    }

    private void requireSuperAdmin(HttpServletRequest request) {
        Long adminId = getAdminId(request);
        AdminUser admin = adminUserRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("管理员不存在"));
        if (admin.getRole() != AdminUser.Role.SUPER_ADMIN) {
            throw new RuntimeException("权限不足，需要超级管理员权限");
        }
    }
}
