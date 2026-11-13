package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import javax.validation.Valid;
import javax.validation.constraints.*;

@RestController
@RequiredArgsConstructor
public class GovernmentDirectoryController {
    private final JdbcTemplate jdbc;
    private final JwtUtil jwt;
    private final AdminUserRepository admins;

    @Data
    public static class Contact {
        @NotBlank @Pattern(regexp = "部门|窗口") private String category;
        @NotBlank @Size(max = 120) private String name;
        @NotBlank @Size(max = 200) private String service;
        @NotBlank @Pattern(regexp = "[0-9]{3,4}-?[0-9]{7,8}|[0-9]{5,11}") private String phone;
        @NotBlank @Size(max = 200) private String source;
        @NotBlank @Size(max = 1000) @Pattern(regexp = "https?://[^\\s]+") private String url;
    }

    @GetMapping("/home/government-directory")
    public ApiResponse<?> list() {
        return ApiResponse.success(jdbc.queryForList(
            "SELECT id, category, name, service, phone, source, url, DATE_FORMAT(updated, '%Y-%m-%d') AS updated FROM government_directory ORDER BY id"));
    }

    private void requireEditor(String token, Long id) {
        if (!jwt.isAdminToken(token.substring(7)) || !admins.findById(id)
                .filter(a -> a.getStatus() == AdminUser.Status.ACTIVE && a.getRole() != AdminUser.Role.READONLY).isPresent()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "当前账号没有编辑权限");
        }
    }

    @PostMapping("/admin/government-directory")
    public ApiResponse<?> create(@Valid @RequestBody Contact c, @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId) {
        requireEditor(token, userId);
        jdbc.update("INSERT INTO government_directory(category,name,service,phone,source,url,updated) VALUES (?,?,?,?,?,?,CURRENT_DATE)",
            c.category, c.name, c.service, c.phone, c.source, c.url);
        return ApiResponse.success("已新增");
    }

    @PutMapping("/admin/government-directory/{id}")
    public ApiResponse<?> update(@PathVariable long id, @Valid @RequestBody Contact c, @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId) {
        requireEditor(token, userId);
        int count = jdbc.update("UPDATE government_directory SET category=?,name=?,service=?,phone=?,source=?,url=?,updated=CURRENT_DATE WHERE id=?",
            c.category, c.name, c.service, c.phone, c.source, c.url, id);
        return count == 1 ? ApiResponse.success("已更新") : ApiResponse.error("记录不存在");
    }

    @DeleteMapping("/admin/government-directory/{id}")
    public ApiResponse<?> delete(@PathVariable long id, @RequestHeader("Authorization") String token, @RequestAttribute("userId") Long userId) {
        requireEditor(token, userId);
        return jdbc.update("DELETE FROM government_directory WHERE id=?", id) == 1
            ? ApiResponse.success("已删除") : ApiResponse.error("记录不存在");
    }
}
