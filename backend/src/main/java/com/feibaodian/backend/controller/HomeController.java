package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.HomeBanner;
import com.feibaodian.backend.service.HomeBannerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
@Slf4j
public class HomeController {

    private final HomeBannerService homeBannerService;

    /**
     * 获取首页轮播图
     */
    @GetMapping("/banners")
    public ApiResponse<List<HomeBanner>> getHomeBanners() {
        try {
            log.info("获取首页轮播图列表");
            List<HomeBanner> banners = homeBannerService.getActiveBanners();
            log.info("获取首页轮播图成功，共{}张", banners.size());
            return ApiResponse.success(banners);
        } catch (Exception e) {
            log.error("获取首页轮播图失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取首页轮播图失败: " + e.getMessage());
        }
    }
}
