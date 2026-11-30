package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.User;
import com.feibaodian.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;


/**
 * 管理员认证与用户管理接口
 *
 * 6.4 GET  /admin/users       — 用户分页列表
 * 6.4 PUT  /admin/users/{id}/status — 切换用户状态
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final UserRepository userRepository;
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
