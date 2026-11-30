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
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private static final Map<String, String> CORE_PAGE_PATHS = Map.of(
        "功能模块:智慧政务", "pages/services/smart-government/smart-government",
        "民生服务:产业发展", "pages/services/industry/industry",
        "政务服务:招商服务", "pages/services/investment/investment");
    private static final Set<String> REQUIRED_MINI_KEYS = Set.of(
        "功能模块:社会治理", "功能模块:惠民服务", "功能模块:数字劳务",
        "政务服务:甘快办", "民生服务:菜鸟速递", FEATURED_AD_KEY);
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
        return ApiResponse.success(new HomeButtonConfig(buttons, hidden, HOME_SECTION_ORDER));
    }

    private static boolean isFeaturedAd(Map<String, Object> button) {
        return AD_SECTION.equals(button.get("section")) && "垠上鲜".equals(button.get("name")) &&
            "mini".equals(button.get("targetType")) && button.get("appId") instanceof String appId &&
            appId.matches("wx[a-fA-F0-9]{16}");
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
            "SELECT id, 0 AS deleted, builtin_key AS builtinKey, section, name, image, app_id AS appId, " +
            "COALESCE(target_type, CASE WHEN app_id = '' THEN 'internal' ELSE 'mini' END) AS targetType, path, description " +
            "FROM mini_program_buttons b WHERE NOT EXISTS (SELECT 1 FROM deleted_builtin_buttons d WHERE d.builtin_key=b.builtin_key) " +
            "UNION ALL SELECT NULL,1,builtin_key,NULL,NULL,NULL,NULL,NULL,NULL,NULL FROM deleted_builtin_buttons ORDER BY id");
        return rows.stream().filter(row -> !retired(row.get("builtinKey"), row.get("section"), row.get("name"), row.get("path"))).toList();
    }

    @PostMapping("/admin/mini-program-buttons")
    @Transactional
    public ApiResponse<?> createButton(@Valid @RequestBody Button button,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        normalizeHomeDestination(button);
        if (button.builtinKey != null) {
            jdbc.update("INSERT INTO mini_program_buttons(builtin_key,section,name,image,app_id,target_type,path,description) VALUES (?,?,?,?,?,?,?,?) "
                    + "ON DUPLICATE KEY UPDATE section=VALUES(section),name=VALUES(name),image=VALUES(image),app_id=VALUES(app_id),target_type=VALUES(target_type),path=VALUES(path),description=COALESCE(VALUES(description),description)",
                button.builtinKey, button.section, button.name.trim(), button.image, button.appId, button.targetType, button.path, button.description);
            if (FEATURED_AD_KEY.equals(button.builtinKey)) {
                jdbc.update("DELETE FROM deleted_builtin_buttons WHERE builtin_key = ?", button.builtinKey);
            }
            return ApiResponse.success("已保存");
        }
        jdbc.update("INSERT INTO mini_program_buttons(section,name,image,app_id,target_type,path,description) VALUES (?,?,?,?,?,?,?)",
            button.section, button.name.trim(), button.image, button.appId, button.targetType, button.path, button.description);
        return ApiResponse.success("已添加");
    }

    @PutMapping("/admin/mini-program-buttons/{buttonId}")
    public ApiResponse<?> editButton(@PathVariable Long buttonId, @Valid @RequestBody Button button,
            @RequestHeader("Authorization") String authorization, @RequestAttribute("userId") Long id) {
        requireEditor(authorization, id);
        normalizeHomeDestination(button);
        int count = jdbc.update("UPDATE mini_program_buttons SET section=?,name=?,image=?,app_id=?,target_type=?,path=?,description=COALESCE(?,description) WHERE id=? AND builtin_key IS NULL",
            button.section, button.name.trim(), button.image, button.appId, button.targetType, button.path, button.description, buttonId);
        return count == 1 ? ApiResponse.success("已保存") : ApiResponse.error("按钮不存在");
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
        return "生活信息".equals(section) || "首页便民服务".equals(section)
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
        @Pattern(regexp = "internal|mini|web|app")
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
        @NotNull @Size(max = 255) @Pattern(regexp = "[a-zA-Z0-9_/-]+[.][a-zA-Z0-9]+")
        private String image;
        @NotNull @Pattern(regexp = "(?:wx[a-fA-F0-9]{16})?")
        private String appId;
        @javax.validation.constraints.AssertTrue(message = "请检查跳转类型、目标地址与 AppID")
        public boolean isDestinationValid() {
            if (path == null || appId == null) return false;
            String type = targetType == null ? (appId.isEmpty() ? "internal" : "mini") : targetType;
            if ((AD_SECTION.equals(section) || (builtinKey != null && REQUIRED_MINI_KEYS.contains(builtinKey))) && !"mini".equals(type)) return false;
            if (FEATURED_AD_KEY.equals(builtinKey) && (!AD_SECTION.equals(section) || name == null || !"垠上鲜".equals(name.trim()))) return false;
            String fixedPath = builtinKey == null ? null : CORE_PAGE_PATHS.get(builtinKey);
            if (fixedPath != null) return "internal".equals(type) && appId.isEmpty() && fixedPath.equals(path);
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
                                   List<String> sectionOrder) {}

    public record SectionVisibility(@NotNull Boolean otherSectionHidden) {}

    @Data
    public static class PathChange {
        @NotNull
        @Size(max = 1024)
        @Pattern(regexp = "(?:[a-zA-Z0-9_-]+(?:/[a-zA-Z0-9_.-]+)*(?:\\?[^\\s\\p{Cntrl}]*)?)?", message = "请输入小程序页面路径")
        private String path;
    }
}
