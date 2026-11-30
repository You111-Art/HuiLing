package com.feibaodian.backend.service.impl;

import com.feibaodian.backend.dto.*;
import com.feibaodian.backend.entity.Attraction;
import com.feibaodian.backend.entity.Specialty;
import com.feibaodian.backend.entity.Town;
import com.feibaodian.backend.entity.TownCultureBanner;
import com.feibaodian.backend.repository.AttractionRepository;
import com.feibaodian.backend.repository.SpecialtyRepository;
import com.feibaodian.backend.repository.TownRepository;
import com.feibaodian.backend.repository.TownCultureBannerRepository;
import com.feibaodian.backend.service.TownCultureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 乡镇风采服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TownCultureServiceImpl implements TownCultureService {
    
    private final TownRepository townRepository;
    private final AttractionRepository attractionRepository;
    private final SpecialtyRepository specialtyRepository;
    private final TownCultureBannerRepository bannerRepository;
    
    // ==================== 乡镇相关 ====================
    
    @Override
    public List<TownResponse> getAllTowns() {
        log.info("获取所有乡镇列表");
        List<Town> towns = townRepository.findByStatusOrderBySortOrderDescIdAsc(Town.TownStatus.ACTIVE);
        return towns.stream()
                .map(TownResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<TownResponse> getTowns(Pageable pageable) {
        log.info("分页获取乡镇列表，页码：{}，大小：{}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Town> townPage = townRepository.findByStatusOrderBySortOrderDescIdAsc(Town.TownStatus.ACTIVE, pageable);
        List<TownResponse> townResponses = townPage.getContent().stream()
                .map(TownResponse::fromEntity)
                .collect(Collectors.toList());
        return new PageImpl<>(townResponses, pageable, townPage.getTotalElements());
    }
    
    @Override
    @Transactional
    public TownResponse getTownById(Long id) {
        log.info("获取乡镇详情，ID：{}", id);
        Optional<Town> townOpt = townRepository.findById(id);
        if (townOpt.isPresent() && townOpt.get().getStatus() == Town.TownStatus.ACTIVE) {
            Town town = townOpt.get();
            // 增加浏览次数
            townRepository.incrementViewCount(id);
            return TownResponse.fromEntity(town);
        }
        throw new RuntimeException("乡镇不存在，ID：" + id);
    }
    
    @Override
    public List<TownResponse> getPopularTowns() {
        log.info("获取热门乡镇列表");
        List<Town> towns = townRepository.findTop10ByStatusOrderByViewCountDescIdAsc(Town.TownStatus.ACTIVE);
        return towns.stream()
                .map(TownResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    // ==================== 景点相关 ====================
    
    @Override
    public List<AttractionResponse> getAllAttractions() {
        log.info("获取所有景点列表");
        List<Attraction> attractions = attractionRepository.findByStatusOrderBySortOrderDescIdAsc(Attraction.AttractionStatus.ACTIVE);
        return attractions.stream()
                .map(this::convertToAttractionResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<AttractionResponse> getAttractions(Pageable pageable) {
        log.info("分页获取景点列表，页码：{}，大小：{}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Attraction> attractionPage = attractionRepository.findByStatusOrderBySortOrderDescIdAsc(Attraction.AttractionStatus.ACTIVE, pageable);
        List<AttractionResponse> attractionResponses = attractionPage.getContent().stream()
                .map(this::convertToAttractionResponse)
                .collect(Collectors.toList());
        return new PageImpl<>(attractionResponses, pageable, attractionPage.getTotalElements());
    }
    
    @Override
    @Transactional
    public AttractionResponse getAttractionById(Long id) {
        log.info("获取景点详情，ID：{}", id);
        Optional<Attraction> attractionOpt = attractionRepository.findById(id);
        if (attractionOpt.isPresent() && attractionOpt.get().getStatus() == Attraction.AttractionStatus.ACTIVE) {
            Attraction attraction = attractionOpt.get();
            // 增加浏览次数
            attractionRepository.incrementViewCount(id);
            return convertToAttractionResponse(attraction);
        }
        throw new RuntimeException("景点不存在，ID：" + id);
    }
    
    @Override
    public List<AttractionResponse> getAttractionsByTownId(Long townId) {
        log.info("根据乡镇ID获取景点列表，乡镇ID：{}", townId);
        List<Attraction> attractions = attractionRepository.findByTownIdAndStatusOrderBySortOrderDescIdAsc(townId, Attraction.AttractionStatus.ACTIVE);
        return attractions.stream()
                .map(this::convertToAttractionResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<AttractionResponse> getAttractionsByType(String type) {
        log.info("根据类型获取景点列表，类型：{}", type);
        List<Attraction> attractions = attractionRepository.findByTypeAndStatusOrderBySortOrderDescIdAsc(type, Attraction.AttractionStatus.ACTIVE);
        return attractions.stream()
                .map(this::convertToAttractionResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<AttractionResponse> getPopularAttractions() {
        log.info("获取热门景点列表");
        List<Attraction> attractions = attractionRepository.findTop10ByStatusOrderByViewCountDescIdAsc(Attraction.AttractionStatus.ACTIVE);
        return attractions.stream()
                .map(this::convertToAttractionResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<AttractionResponse> getHighRatedAttractions() {
        log.info("获取高评分景点列表");
        List<Attraction> attractions = attractionRepository.findByRatingGreaterThanEqualAndStatusOrderByRatingDescIdAsc(
                new BigDecimal("4.5"), Attraction.AttractionStatus.ACTIVE);
        return attractions.stream()
                .map(this::convertToAttractionResponse)
                .collect(Collectors.toList());
    }
    
    // ==================== 特产相关 ====================
    
    @Override
    public List<SpecialtyResponse> getAllSpecialties() {
        log.info("获取所有特产列表");
        List<Specialty> specialties = specialtyRepository.findByStatusOrderBySortOrderDescIdAsc(Specialty.SpecialtyStatus.ACTIVE);
        return specialties.stream()
                .map(this::convertToSpecialtyResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<SpecialtyResponse> getSpecialties(Pageable pageable) {
        log.info("分页获取特产列表，页码：{}，大小：{}", pageable.getPageNumber(), pageable.getPageSize());
        Page<Specialty> specialtyPage = specialtyRepository.findByStatusOrderBySortOrderDescIdAsc(Specialty.SpecialtyStatus.ACTIVE, pageable);
        List<SpecialtyResponse> specialtyResponses = specialtyPage.getContent().stream()
                .map(this::convertToSpecialtyResponse)
                .collect(Collectors.toList());
        return new PageImpl<>(specialtyResponses, pageable, specialtyPage.getTotalElements());
    }
    
    @Override
    @Transactional
    public SpecialtyResponse getSpecialtyById(Long id) {
        log.info("获取特产详情，ID：{}", id);
        Optional<Specialty> specialtyOpt = specialtyRepository.findById(id);
        if (specialtyOpt.isPresent() && specialtyOpt.get().getStatus() == Specialty.SpecialtyStatus.ACTIVE) {
            Specialty specialty = specialtyOpt.get();
            // 增加浏览次数
            specialtyRepository.incrementViewCount(id);
            return convertToSpecialtyResponse(specialty);
        }
        throw new RuntimeException("特产不存在，ID：" + id);
    }
    
    @Override
    public List<SpecialtyResponse> getSpecialtiesByTownId(Long townId) {
        log.info("根据乡镇ID获取特产列表，乡镇ID：{}", townId);
        List<Specialty> specialties = specialtyRepository.findByTownIdAndStatusOrderBySortOrderDescIdAsc(townId, Specialty.SpecialtyStatus.ACTIVE);
        return specialties.stream()
                .map(this::convertToSpecialtyResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<SpecialtyResponse> getSpecialtiesByCategory(String category) {
        log.info("根据分类获取特产列表，分类：{}", category);
        List<Specialty> specialties = specialtyRepository.findByCategoryAndStatusOrderBySortOrderDescIdAsc(category, Specialty.SpecialtyStatus.ACTIVE);
        return specialties.stream()
                .map(this::convertToSpecialtyResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<SpecialtyResponse> getPopularSpecialties() {
        log.info("获取热门特产列表");
        List<Specialty> specialties = specialtyRepository.findTop10ByStatusOrderByViewCountDescIdAsc(Specialty.SpecialtyStatus.ACTIVE);
        return specialties.stream()
                .map(this::convertToSpecialtyResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<SpecialtyResponse> getBestSellingSpecialties() {
        log.info("获取热销特产列表");
        List<Specialty> specialties = specialtyRepository.findTop10ByStatusOrderBySalesCountDescIdAsc(Specialty.SpecialtyStatus.ACTIVE);
        return specialties.stream()
                .map(this::convertToSpecialtyResponse)
                .collect(Collectors.toList());
    }
    
    // ==================== 搜索相关 ====================
    
    @Override
    public TownCultureSearchResponse searchByKeyword(String keyword) {
        log.info("根据关键词搜索，关键词：{}", keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            return new TownCultureSearchResponse(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }
        
        String searchKeyword = keyword.trim();
        
        // 搜索乡镇
        List<Town> towns = townRepository.searchByKeyword(searchKeyword, Town.TownStatus.ACTIVE);
        List<TownResponse> townResponses = towns.stream()
                .map(TownResponse::fromEntity)
                .collect(Collectors.toList());
        
        // 搜索景点
        List<Attraction> attractions = attractionRepository.searchByKeyword(searchKeyword, Attraction.AttractionStatus.ACTIVE);
        List<AttractionResponse> attractionResponses = attractions.stream()
                .map(this::convertToAttractionResponse)
                .collect(Collectors.toList());
        
        // 搜索特产
        List<Specialty> specialties = specialtyRepository.searchByKeyword(searchKeyword, Specialty.SpecialtyStatus.ACTIVE);
        List<SpecialtyResponse> specialtyResponses = specialties.stream()
                .map(this::convertToSpecialtyResponse)
                .collect(Collectors.toList());
        
        return new TownCultureSearchResponse(townResponses, attractionResponses, specialtyResponses);
    }
    
    @Override
    public TownCultureSearchResponse search(String keyword, String type) {
        log.info("综合搜索，关键词：{}，类型：{}", keyword, type);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            // 如果没有关键词，按类型返回数据
            if ("towns".equals(type)) {
                List<TownResponse> towns = getAllTowns();
                return new TownCultureSearchResponse(towns, new ArrayList<>(), new ArrayList<>());
            } else if ("attractions".equals(type)) {
                List<AttractionResponse> attractions = getAllAttractions();
                return new TownCultureSearchResponse(new ArrayList<>(), attractions, new ArrayList<>());
            } else if ("specialties".equals(type)) {
                List<SpecialtyResponse> specialties = getAllSpecialties();
                return new TownCultureSearchResponse(new ArrayList<>(), new ArrayList<>(), specialties);
            }
        }
        
        TownCultureSearchResponse searchResult = searchByKeyword(keyword);
        
        // 根据类型筛选结果
        if ("towns".equals(type)) {
            return new TownCultureSearchResponse(searchResult.getTowns(), new ArrayList<>(), new ArrayList<>());
        } else if ("attractions".equals(type)) {
            return new TownCultureSearchResponse(new ArrayList<>(), searchResult.getAttractions(), new ArrayList<>());
        } else if ("specialties".equals(type)) {
            return new TownCultureSearchResponse(new ArrayList<>(), new ArrayList<>(), searchResult.getSpecialties());
        }
        
        return searchResult;
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 转换景点实体为响应DTO（包含乡镇名称）
     */
    private AttractionResponse convertToAttractionResponse(Attraction attraction) {
        AttractionResponse response = AttractionResponse.fromEntity(attraction);
        
        // 设置乡镇名称
        if (attraction.getTownId() != null) {
            Optional<Town> townOpt = townRepository.findById(attraction.getTownId());
            townOpt.ifPresent(town -> response.setTownName(town.getName()));
        }
        
        return response;
    }
    
    /**
     * 转换特产实体为响应DTO（包含乡镇名称）
     */
    private SpecialtyResponse convertToSpecialtyResponse(Specialty specialty) {
        SpecialtyResponse response = SpecialtyResponse.fromEntity(specialty);
        
        // 设置乡镇名称
        if (specialty.getTownId() != null) {
            Optional<Town> townOpt = townRepository.findById(specialty.getTownId());
            townOpt.ifPresent(town -> response.setTownName(town.getName()));
        }
        
        return response;
    }
    
    // ==================== 轮播图相关 ====================
    
    @Override
    public List<BannerResponse> getAllBanners() {
        log.info("获取所有轮播图列表");
        List<TownCultureBanner> banners = bannerRepository.findByStatusOrderBySortOrderDescIdAsc(TownCultureBanner.BannerStatus.ACTIVE);
        return banners.stream()
                .map(BannerResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BannerResponse> getActiveBanners() {
        log.info("获取当前有效的轮播图列表");
        LocalDateTime currentTime = LocalDateTime.now();
        List<TownCultureBanner> banners = bannerRepository.findActiveBanners(TownCultureBanner.BannerStatus.ACTIVE, currentTime);
        return banners.stream()
                .map(BannerResponse::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public BannerResponse getBannerById(Long id) {
        log.info("获取轮播图详情，ID：{}", id);
        Optional<TownCultureBanner> bannerOpt = bannerRepository.findById(id);
        if (bannerOpt.isPresent()) {
            TownCultureBanner banner = bannerOpt.get();
            return BannerResponse.fromEntity(banner);
        }
        throw new RuntimeException("轮播图不存在，ID：" + id);
    }
    
    @Override
    @Transactional
    public void incrementBannerClickCount(Long id) {
        log.info("增加轮播图点击次数，ID：{}", id);
        bannerRepository.incrementClickCount(id);
    }
}
