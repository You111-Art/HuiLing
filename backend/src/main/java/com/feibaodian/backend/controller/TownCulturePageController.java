package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TownCulturePageController {
    private final JdbcTemplate jdbc;
    private static final List<String> FIELDS = Arrays.asList("pageTitle", "searchHint", "townTab", "townTitle", "townIntro", "attractionTab", "attractionTitle", "attractionIntro", "specialtyTab", "specialtyTitle", "specialtyIntro");

    @GetMapping("/town-culture/page-settings")
    public ApiResponse<?> getSettings() {
        return ApiResponse.success(jdbc.queryForMap("SELECT " + String.join(", ", FIELDS) + " FROM town_culture_page WHERE id = 1"));
    }

    @PutMapping("/admin/town-culture/page-settings")
    public ApiResponse<?> saveSettings(@RequestBody Map<String, String> settings) {
        for (String field : FIELDS) {
            if (settings.get(field) == null || settings.get(field).length() > 200) {
                return ApiResponse.error("请完整填写页面配置，每项最多 200 字");
            }
        }
        String assignments = FIELDS.stream().map(field -> field + " = ?").collect(Collectors.joining(", "));
        jdbc.update("UPDATE town_culture_page SET " + assignments + " WHERE id = 1",
                FIELDS.stream().map(settings::get).toArray());
        return ApiResponse.success("已保存");
    }
}
