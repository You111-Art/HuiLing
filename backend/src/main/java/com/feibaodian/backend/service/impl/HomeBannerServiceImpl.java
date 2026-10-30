package com.feibaodian.backend.service.impl;

import com.feibaodian.backend.entity.HomeBanner;
import com.feibaodian.backend.repository.HomeBannerRepository;
import com.feibaodian.backend.service.HomeBannerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HomeBannerServiceImpl implements HomeBannerService {

    private final HomeBannerRepository homeBannerRepository;

    @Override
    public List<HomeBanner> getActiveBanners() {
        log.debug("获取启用状态的轮播图列表");
        return homeBannerRepository.findActiveBannersOrderBySortOrder();
    }

    @Override
    public List<HomeBanner> getAllBanners() {
        log.debug("获取所有轮播图列表");
        return homeBannerRepository.findAll();
    }

    @Override
    public HomeBanner getBannerById(Long id) {
        log.debug("根据ID获取轮播图: {}", id);
        return homeBannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("轮播图不存在"));
    }

    @Override
    @Transactional
    public HomeBanner createBanner(HomeBanner banner) {
        log.debug("创建轮播图: {}", banner.getTitle());
        return homeBannerRepository.save(banner);
    }

    @Override
    @Transactional
    public HomeBanner updateBanner(Long id, HomeBanner banner) {
        log.debug("更新轮播图: {}", id);
        HomeBanner existingBanner = getBannerById(id);
        
        existingBanner.setTitle(banner.getTitle());
        existingBanner.setImage(banner.getImage());
        existingBanner.setLinkUrl(banner.getLinkUrl());
        existingBanner.setStatus(banner.getStatus());
        existingBanner.setSortOrder(banner.getSortOrder());
        
        return homeBannerRepository.save(existingBanner);
    }

    @Override
    @Transactional
    public void deleteBanner(Long id) {
        log.debug("删除轮播图: {}", id);
        HomeBanner banner = getBannerById(id);
        homeBannerRepository.delete(banner);
    }

    @Override
    @Transactional
    public HomeBanner updateBannerStatus(Long id, HomeBanner.BannerStatus status) {
        log.debug("更新轮播图状态: {} -> {}", id, status);
        HomeBanner banner = getBannerById(id);
        banner.setStatus(status);
        return homeBannerRepository.save(banner);
    }
}
