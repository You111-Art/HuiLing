package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@RestController
@RequiredArgsConstructor
public class MiniProgramLinkController {
    private final JdbcTemplate jdbc;
    private final JwtUtil jwt;
    private final AdminUserRepository admins;

    @GetMapping("/home/mini-program-links")
    public ApiResponse<?> list() {
        return ApiResponse.success(jdbc.queryForList(
            "SELECT app_id AS appId, name, path FROM mini_program_links ORDER BY name"));
    }

    @PutMapping("/admin/mini-program-links/{appId}")
    public ApiResponse<?> update(@PathVariable String appId, @Valid @RequestBody PathChange change,
                                 @RequestHeader("Authorization") String authorization,
                                 @RequestAttribute("userId") Long userId) {
        requireEditor(authorization, userId);
        int count = jdbc.update("UPDATE mini_program_links SET path = ? WHERE app_id = ?", change.path, appId);
        return count == 1 ? ApiResponse.success("已保存") : ApiResponse.error("入口不存在");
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

    @GetMapping("/home/mini-program-buttons")
    public ApiResponse<?> buttons() {
        return ApiResponse.success(jdbc.queryForList(
            "SELECT id, 0 AS deleted, builtin_key AS builtinKey, section, name, image, app_id AS appId, COALESCE(target_type, IF(app_id = '', 'internal', 'mini')) AS targetType, path FROM mini_program_buttons b WHERE NOT EXISTS (SELECT 1 FROM deleted_builtin_buttons d WHERE d.builtin_key=b.builtin_key) " +
            "UNION ALL SELECT NULL,1,builtin_key,NULL,NULL,NULL,NULL,NULL,NULL FROM deleted_builtin_buttons ORDER BY id"));
    }

    @PostMapping("/admin/mini-program-buttons")
    public ApiResponse<?> createButton(@Valid @RequestBody Button button,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        normalizeHomeDestination(button);
        if (button.builtinKey != null) {
            jdbc.update("INSERT INTO mini_program_buttons(builtin_key,section,name,image,app_id,target_type,path) VALUES (?,?,?,?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE name=VALUES(name),image=VALUES(image),app_id=VALUES(app_id),target_type=VALUES(target_type),path=VALUES(path)",
                button.builtinKey, button.section, button.name.trim(), button.image, button.appId, button.targetType, button.path);
            return ApiResponse.success("已保存");
        }
        jdbc.update("INSERT INTO mini_program_buttons(section,name,image,app_id,target_type,path) VALUES (?,?,?,?,?,?)",
            button.section, button.name.trim(), button.image, button.appId, button.targetType, button.path);
        return ApiResponse.success("已添加");
    }

    @PutMapping("/admin/mini-program-buttons/{buttonId}")
    public ApiResponse<?> editButton(@PathVariable Long buttonId, @Valid @RequestBody Button button,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        normalizeHomeDestination(button);
        int count = jdbc.update("UPDATE mini_program_buttons SET section=?,name=?,image=?,app_id=?,target_type=?,path=? WHERE id=?",
            button.section, button.name.trim(), button.image, button.appId, button.targetType, button.path, buttonId);
        return count == 1 ? ApiResponse.success("已保存") : ApiResponse.error("按钮不存在");
    }

    @DeleteMapping("/admin/mini-program-buttons/builtin")
    public ApiResponse<?> removeBuiltin(@RequestParam String key, @RequestHeader("Authorization") String authorization,
            @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        if (key.isEmpty() || key.length() > 96) return ApiResponse.error("无效的按钮标识");
        jdbc.update("INSERT INTO deleted_builtin_buttons(builtin_key) VALUES (?) ON DUPLICATE KEY UPDATE builtin_key=VALUES(builtin_key)", key);
        return ApiResponse.success("已删除");
    }

    @DeleteMapping("/admin/mini-program-buttons/{buttonId}")
    public ApiResponse<?> removeButton(@PathVariable Long buttonId, @RequestHeader("Authorization") String authorization,
            @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        jdbc.update("DELETE FROM mini_program_buttons WHERE id=?", buttonId);
        return ApiResponse.success("已删除");
    }

    // Keep existing section and builtin keys so saved overrides remain effective on home.
    private void normalizeHomeDestination(Button button) {
        if (button.appId.isEmpty() && (button.targetType == null || "internal".equals(button.targetType))
                && button.path.matches("pages/services/services(?:\\?.*)?")) {
            button.path = "pages/index/index";
        }
    }

    @lombok.Getter
    @lombok.Setter
    public static class Button {
        @Pattern(regexp = "internal|mini|web|app")
        private String targetType;
        @Size(max = 96)
        private String builtinKey;
        @NotNull @Size(max = 1024)
        private String path;
        @NotNull @Pattern(regexp = "首页广告位|生活信息|今日安定|便民导航|智慧政策|产业发展|招商服务|其他功能|首页快捷服务|首页便民服务|便民服务|政务服务|交通出行|民生服务|文化教育")
        private String section;
        @javax.validation.constraints.NotBlank @Size(max = 32)
        private String name;
        @NotNull @Size(max = 255) @Pattern(regexp = "[a-zA-Z0-9_/-]+[.][a-zA-Z0-9]+")
        private String image;
        @NotNull @Pattern(regexp = "(?:wx[a-fA-F0-9]{16})?")
        private String appId;
        @javax.validation.constraints.AssertTrue(message = "请检查跳转类型、目标地址与 AppID")
        public boolean isDestinationValid() {
            if (path == null || appId == null) return false;
            String type = targetType == null ? (appId.isEmpty() ? "internal" : "mini") : targetType;
            if ("web".equals(type)) {
                try {
                    java.net.URI uri = java.net.URI.create(path);
                    return appId.isEmpty() && "https".equalsIgnoreCase(uri.getScheme())
                        && uri.getHost() != null && uri.getUserInfo() == null;
                } catch (IllegalArgumentException e) { return false; }
            }
            if ("app".equals(type)) return !appId.isEmpty();
            boolean validPath = path.matches("[a-zA-Z0-9_-]+(?:/[a-zA-Z0-9_.-]+)*(?:\\?[^\\s\\p{Cntrl}]*)?");
            if ("mini".equals(type)) return !appId.isEmpty() && (path.isEmpty() || validPath);
            return "internal".equals(type) && appId.isEmpty() && validPath;
        }
    }

    @Data
    public static class PathChange {
        @NotNull
        @Size(max = 1024)
        @Pattern(regexp = "(?:[a-zA-Z0-9_-]+(?:/[a-zA-Z0-9_.-]+)*(?:\\?[^\\s\\p{Cntrl}]*)?)?", message = "请输入小程序页面路径")
        private String path;
    }
}
