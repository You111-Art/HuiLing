package com.feibaodian.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.service.NewsPageSettingsService;
import com.feibaodian.backend.service.NewsPageSettingsService.Settings;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class NewsPageSettingsController {
    private final NewsPageSettingsService settingsService;

    @GetMapping("/news/page-settings")
    public ApiResponse<Settings> getSettings() throws JsonProcessingException {
        return ApiResponse.success(settingsService.getSettings());
    }

    @PutMapping("/admin/news/page-settings")
    public ApiResponse<Void> saveSettings(@RequestBody Settings settings) throws JsonProcessingException {
        try {
            settingsService.saveSettings(settings);
            return ApiResponse.success("已保存", null);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
