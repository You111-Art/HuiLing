package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.HomeBanner;

import java.util.List;

public interface HomeBannerService {

    /**
     * 获取启用状态的轮播图列表
     */
    List<HomeBanner> getActiveBanners();

    /**
     * 获取所有轮播图
     */
    List<HomeBanner> getAllBanners();

    /**
     * 根据ID获取轮播图
     */
    HomeBanner getBannerById(Long id);

    /**
     * 创建轮播图
     */
    HomeBanner createBanner(HomeBanner banner);

    /**
     * 更新轮播图
     */
    HomeBanner updateBanner(Long id, HomeBanner banner);

    /**
     * 删除轮播图
     */
    void deleteBanner(Long id);

    /**
     * 启用/禁用轮播图
     */
    HomeBanner updateBannerStatus(Long id, HomeBanner.BannerStatus status);
}
