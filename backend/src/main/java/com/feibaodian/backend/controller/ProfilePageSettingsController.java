package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProfilePageSettingsController {
    public record Settings(String bannerImage) {}

    private final JdbcTemplate jdbc;

    @GetMapping("/profile/page-settings")
    public ApiResponse<Settings> getSettings() {
        String banner = jdbc.queryForList("SELECT banner_image FROM profile_page_settings WHERE id = 1", String.class)
                .stream().findFirst().orElse("");
        return ApiResponse.success(new Settings(banner));
    }

    @PutMapping("/admin/profile/page-settings")
    public ApiResponse<Void> saveSettings(@RequestBody Settings settings) {
        if (settings.bannerImage() == null) return ApiResponse.error("缺少顶部横幅设置");
        String banner = settings.bannerImage().trim();
        if (banner.length() > 500) return ApiResponse.error("横幅图片路径过长");
        jdbc.update("INSERT INTO profile_page_settings (id, banner_image) VALUES (1, ?) " +
                "ON DUPLICATE KEY UPDATE banner_image = VALUES(banner_image)", banner);
        return ApiResponse.success("已保存", null);
    }
}
