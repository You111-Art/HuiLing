package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@RestController
@RequiredArgsConstructor
public class MiniProgramLinkController {
    private static final String OTHER_SECTION = "其他功能";
    private static final String AD_SECTION = "首页广告位";
    private static final String FEATURED_AD_KEY = "首页广告位:垠上鲜";
    // 快捷服务（modules）与便民导航（quick）分开成块，广告位（ads）排在便民导航之前。
    // 小程序与管理端都按此顺序渲染，修改时三端同步。
    private static final List<String> HOME_SECTION_ORDER = List.of(
        "search", "carousel", "modules", "ads", "quick", "policy", "news");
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
        return ApiResponse.success(listButtons());
    }

    @GetMapping(value = "/home/mini-program-buttons", params = "includeVisibility=true")
    public ApiResponse<HomeButtonConfig> buttonsWithVisibility() {
        boolean hidden = Boolean.TRUE.equals(jdbc.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM mini_program_section_visibility WHERE section = ? AND hidden = TRUE)",
            Boolean.class, OTHER_SECTION));
        List<Map<String, Object>> buttons = new ArrayList<>(listButtons());
        if (buttons.stream().noneMatch(MiniProgramLinkController::isFeaturedAd)) {
            buttons.add(Map.of(
                "id", -1, "builtinKey", FEATURED_AD_KEY, "section", AD_SECTION, "name", "垠上鲜",
                "image", "/images/home/yinshangxian-banner.webp", "targetType", "mini",
                "appId", "wx05672d98a7059c3a", "path", ""));
        }
        Map<String, Integer> priorities = new HashMap<>();
        jdbc.query("SELECT builtin_key, button_id, priority FROM mini_program_button_priorities", rs -> {
            String builtinKey = rs.getString("builtin_key");
            String key = builtinKey != null ? builtinKey : "custom-" + rs.getLong("button_id");
            priorities.put(key, rs.getInt("priority"));
        });
        return ApiResponse.success(new HomeButtonConfig(buttons, hidden, HOME_SECTION_ORDER, priorities));
    }

    private static boolean isFeaturedAd(Map<String, Object> button) {
        return FEATURED_AD_KEY.equals(button.get("builtinKey")) ||
            (AD_SECTION.equals(button.get("section")) && "垠上鲜".equals(button.get("name")));
    }

    @PutMapping("/admin/mini-program-sections/other-visibility")
    public ApiResponse<Boolean> updateOtherSectionVisibility(@Valid @RequestBody SectionVisibility change,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        jdbc.update("INSERT INTO mini_program_section_visibility (section, hidden) VALUES (?, ?) " +
            "ON DUPLICATE KEY UPDATE hidden = VALUES(hidden)", OTHER_SECTION, change.otherSectionHidden());
        return ApiResponse.success(change.otherSectionHidden());
    }

    private List<Map<String, Object>> listButtons() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "SELECT id, 0 AS deleted, builtin_key AS builtinKey, section, name, image, background_image AS \"backgroundImage\", app_id AS appId, " +
            "COALESCE(target_type, CASE WHEN app_id = '' THEN 'internal' ELSE 'mini' END) AS \"targetType\", path, description " +
            "FROM mini_program_buttons b WHERE NOT EXISTS (SELECT 1 FROM deleted_builtin_buttons d WHERE d.builtin_key=b.builtin_key) " +
            "UNION ALL SELECT NULL,1,builtin_key,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL FROM deleted_builtin_buttons ORDER BY id");
        return rows.stream().filter(row -> !retired(row.get("builtinKey"), row.get("section"), row.get("name"), row.get("path"))).toList();
    }

    @PostMapping("/admin/mini-program-buttons")
    @Transactional
    public ApiResponse<?> createButton(@Valid @RequestBody Button button,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        normalizeHomeDestination(button);
        if (button.builtinKey != null) {
            jdbc.update("INSERT INTO mini_program_buttons(builtin_key,section,name,image,background_image,app_id,target_type,path,description) VALUES (?,?,?,?,?,?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE section=VALUES(section),name=VALUES(name),image=VALUES(image),background_image=COALESCE(VALUES(background_image),background_image),app_id=VALUES(app_id),target_type=VALUES(target_type),path=VALUES(path),description=COALESCE(VALUES(description),description)",
                button.builtinKey, button.section, button.name.trim(), button.image, button.backgroundImage, button.appId, button.targetType, button.path, button.description);
            if (FEATURED_AD_KEY.equals(button.builtinKey)) {
                jdbc.update("DELETE FROM deleted_builtin_buttons WHERE builtin_key = ?", button.builtinKey);
            }
            if (button.priority != null) saveBuiltinPriority(button.builtinKey, button.priority);
            return ApiResponse.success("已保存");
        }
        jdbc.update("INSERT INTO mini_program_buttons(section,name,image,background_image,app_id,target_type,path,description) VALUES (?,?,?,?,?,?,?,?)",
            button.section, button.name.trim(), button.image, button.backgroundImage, button.appId, button.targetType, button.path, button.description);
        if (button.priority != null) {
            // 同一事务连接上取刚插入的按钮 ID。
            jdbc.update("INSERT INTO mini_program_button_priorities(button_id,priority) VALUES (LAST_INSERT_ID(),?)", button.priority);
        }
        return ApiResponse.success("已添加");
    }

    @PutMapping("/admin/mini-program-buttons/priority")
    public ApiResponse<?> updatePriority(@Valid @RequestBody PriorityChange change,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        if (change.builtinKey() != null) {
            saveBuiltinPriority(change.builtinKey(), change.priority());
        } else {
            int count = jdbc.update("INSERT INTO mini_program_button_priorities(button_id,priority) " +
                "SELECT id,? FROM mini_program_buttons WHERE id=? AND builtin_key IS NULL " +
                "ON DUPLICATE KEY UPDATE priority=VALUES(priority)", change.priority(), change.buttonId());
            if (count == 0 && !Boolean.TRUE.equals(jdbc.queryForObject(
                    "SELECT EXISTS (SELECT 1 FROM mini_program_buttons WHERE id=? AND builtin_key IS NULL)",
                    Boolean.class, change.buttonId()))) return ApiResponse.error("按钮不存在");
        }
        return ApiResponse.success("优先级已保存");
    }

    private void saveBuiltinPriority(String key, int priority) {
        jdbc.update("INSERT INTO mini_program_button_priorities(builtin_key,priority) VALUES (?,?) " +
            "ON DUPLICATE KEY UPDATE priority=VALUES(priority)", key, priority);
    }

    @PutMapping("/admin/mini-program-buttons/{buttonId}")
    @Transactional
    public ApiResponse<?> editButton(@PathVariable Long buttonId, @Valid @RequestBody Button button,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        normalizeHomeDestination(button);
        int count = jdbc.update("UPDATE mini_program_buttons SET section=?,name=?,image=?,background_image=COALESCE(?,background_image),app_id=?,target_type=?,path=?,description=COALESCE(?,description) WHERE id=? AND builtin_key IS NULL",
            button.section, button.name.trim(), button.image, button.backgroundImage, button.appId, button.targetType, button.path, button.description, buttonId);
        if (count != 1) return ApiResponse.error("按钮不存在");
        if (button.priority != null) {
            jdbc.update("INSERT INTO mini_program_button_priorities(button_id,priority) VALUES (?,?) " +
                "ON DUPLICATE KEY UPDATE priority=VALUES(priority)", buttonId, button.priority);
        }
        return ApiResponse.success("已保存");
    }

    @DeleteMapping("/admin/mini-program-buttons/builtin")
    public ApiResponse<?> removeBuiltin(@RequestParam String key, @RequestHeader("Authorization") String authorization,
            @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        if (key.isEmpty() || key.length() > 96) return ApiResponse.error("无效的按钮标识");
        if (FEATURED_AD_KEY.equals(key)) return ApiResponse.error("首页固定广告仅支持修改配置");
        jdbc.update("INSERT INTO deleted_builtin_buttons(builtin_key) VALUES (?) ON DUPLICATE KEY UPDATE builtin_key=VALUES(builtin_key)", key);
        return ApiResponse.success("已删除");
    }

    @DeleteMapping("/admin/mini-program-buttons/{buttonId}")
    public ApiResponse<?> removeButton(@PathVariable Long buttonId, @RequestHeader("Authorization") String authorization,
            @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        int count = jdbc.update("DELETE FROM mini_program_buttons WHERE id=? AND builtin_key IS NULL", buttonId);
        return count == 1 ? ApiResponse.success("已删除") : ApiResponse.error("自定义按钮不存在");
    }

    private static boolean retired(Object key, Object section, Object name, Object path) {
        String retiredNames = "家政服务|养老服务|儿童帮扶|乡镇风采|反诈宣传|保险服务";
        return "功能模块:智慧政务".equals(key)
                || "生活信息".equals(section) || "首页便民服务".equals(section)
                || (key == null && "便民服务".equals(section))
                || String.valueOf(key).matches(".+:(" + retiredNames + ")")
                || String.valueOf(name).matches(retiredNames)
                || String.valueOf(path).trim().matches("/?pages/services/(town-culture|housekeeping|anti-fraud|elderly-care|children-vaccine|insurance)/.*");
    }

    private void normalizeHomeDestination(Button button) {
        if (retired(button.builtinKey, button.section, button.name.trim(), button.path)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "该功能已下线");
        button.path = button.path.trim();
        if (button.targetType == null) button.targetType = button.appId.isEmpty() ? "internal" : "mini";
        if ("internal".equals(button.targetType)
                && button.path.matches("pages/services/services(?:\\?.*)?")) {
            button.path = "pages/index/index";
        }
    }

    // 微信「复制链接」得到的小程序链接，例如 #小程序://腾讯地图/找充电桩/b6FqXv830qJDpsr。
    private static boolean isShortLink(String path) {
        return path.startsWith("#小程序://") || path.startsWith("#小游戏://");
    }

    @lombok.Getter
    @lombok.Setter
    public static class Button {
        private Integer priority;
        @Pattern(regexp = "internal|mini|web|app|unavailable")
        private String targetType;
        @Size(max = 96)
        private String builtinKey;
        @NotNull @Size(max = 1024)
        private String path;
        @NotNull @Pattern(regexp = "首页广告位|今日安定|功能模块|快捷服务|政策速递|便民导航|智慧政策|产业发展|招商服务|其他功能|首页快捷服务|便民服务|政务服务|交通出行|民生服务|文化教育")
        private String section;
        @javax.validation.constraints.NotBlank @Size(max = 32)
        private String name;
        @Size(max = 80)
        private String description;
        @NotNull @Size(max = 255) @Pattern(regexp = "(?:[a-zA-Z0-9_/-]+[.][a-zA-Z0-9]+)?")
        private String image = "";
        @Size(max = 255) @Pattern(regexp = "(?:[a-zA-Z0-9_/-]+[.][a-zA-Z0-9]+)?")
        private String backgroundImage;
        @NotNull @Pattern(regexp = "(?:wx[a-fA-F0-9]{16})?")
        private String appId;
        @javax.validation.constraints.AssertTrue(message = "请上传广告图片")
        public boolean isAdImageValid() {
            return !AD_SECTION.equals(section) || (image != null && !image.isEmpty());
        }
        @javax.validation.constraints.AssertTrue(message = "请检查跳转类型、目标地址与 AppID")
        public boolean isDestinationValid() {
            if (path == null || appId == null) return false;
            String type = targetType == null ? (appId.isEmpty() ? "internal" : "mini") : targetType;
            if (FEATURED_AD_KEY.equals(builtinKey) && (!AD_SECTION.equals(section) || name == null || !"垠上鲜".equals(name.trim()))) return false;
            if ("unavailable".equals(type)) return appId.isEmpty() && path.isEmpty();
            if ("web".equals(type)) {
                try {
                    java.net.URI uri = java.net.URI.create(path);
                    return appId.isEmpty() && "https".equalsIgnoreCase(uri.getScheme())
                        && uri.getHost() != null && uri.getUserInfo() == null;
                } catch (IllegalArgumentException e) { return false; }
            }
            if ("app".equals(type)) return !appId.isEmpty();
            boolean validPath = path.matches("[a-zA-Z0-9_-]+(?:/[a-zA-Z0-9_.-]+)*(?:\\?[^\\s\\p{Cntrl}]*)?");
            if ("mini".equals(type)) {
                if (isShortLink(path)) return appId.isEmpty() || appId.matches("wx[a-fA-F0-9]{16}");
                return !appId.isEmpty() && (path.isEmpty() || validPath);
            }
            return "internal".equals(type) && appId.isEmpty() && validPath && !isShortLink(path);
        }
    }

    public record HomeButtonConfig(List<Map<String, Object>> buttons, boolean otherSectionHidden,
                                   List<String> sectionOrder, Map<String, Integer> buttonPriorities) {}

    public record PriorityChange(@Size(min = 1, max = 96) String builtinKey, Long buttonId, @NotNull Integer priority) {
        @javax.validation.constraints.AssertTrue(message = "请选择一个按钮")
        public boolean isSingleButton() { return (builtinKey == null) != (buttonId == null); }
    }

    public record SectionVisibility(@NotNull Boolean otherSectionHidden) {}

    @Data
    public static class PathChange {
        @NotNull
        @Size(max = 1024)
        @Pattern(regexp = "(?:[a-zA-Z0-9_-]+(?:/[a-zA-Z0-9_.-]+)*(?:\\?[^\\s\\p{Cntrl}]*)?)?", message = "请输入小程序页面路径")
        private String path;
    }
}
