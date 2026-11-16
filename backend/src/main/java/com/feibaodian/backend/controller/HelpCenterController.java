package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@RestController
@RequiredArgsConstructor
public class HelpCenterController {
    private final JdbcTemplate jdbc;
    private final JwtUtil jwt;
    private final AdminUserRepository admins;

    @GetMapping("/home/help-center")
    public ApiResponse<?> get() {
        java.util.List<java.util.Map<String, Object>> rows = jdbc.queryForList(
            "SELECT title, content FROM help_center WHERE id = 1");
        return ApiResponse.success(rows.isEmpty() ? java.util.Collections.emptyMap() : rows.get(0));
    }

    @PutMapping("/admin/help-center")
    public ApiResponse<?> save(@Valid @RequestBody HelpContent content,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long userId) {
        requireEditor(authorization, userId);
        jdbc.update("INSERT INTO help_center(id,title,content) VALUES (1,?,?) ON DUPLICATE KEY UPDATE title=VALUES(title),content=VALUES(content)",
            content.title.trim(), content.content.trim());
        return ApiResponse.success("已保存");
    }

    @GetMapping("/home/help-center/articles")
    public ApiResponse<?> list() {
        return ApiResponse.success(jdbc.queryForList("SELECT id,title,content FROM help_center ORDER BY id DESC"));
    }

    @PostMapping("/admin/help-center/articles")
    public ApiResponse<?> create(@Valid @RequestBody HelpContent content,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long userId) {
        requireEditor(authorization, userId);
        jdbc.update("INSERT INTO help_center(title,content) VALUES (?,?)", content.title.trim(), content.content.trim());
        return ApiResponse.success("已新增");
    }

    @PutMapping("/admin/help-center/articles/{id}")
    public ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody HelpContent content,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long userId) {
        requireEditor(authorization, userId);
        int count = jdbc.update("UPDATE help_center SET title=?,content=? WHERE id=?", content.title.trim(), content.content.trim(), id);
        return count == 1 ? ApiResponse.success("已保存") : ApiResponse.error("帮助信息不存在");
    }

    private void requireEditor(String authorization, Long userId) {
        if (!jwt.isAdminToken(authorization.substring(7))) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "请重新登录管理端");
        }
        AdminUser admin = admins.findById(userId).orElse(null);
        if (admin == null || admin.getStatus() != AdminUser.Status.ACTIVE ||
                admin.getRole() == AdminUser.Role.READONLY) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "当前账号没有编辑权限");
        }
    }

    @Data
    public static class HelpContent {
        @NotBlank @Size(max = 100)
        private String title;
        @NotBlank @Size(max = 20000)
        private String content;
    }
}
