package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 乡镇风采服务接口
 */
public interface TownCultureService {
    
    // ==================== 乡镇相关 ====================
    
    /**
     * 获取所有乡镇列表
     */
    List<TownResponse> getAllTowns();
    
    /**
     * 分页获取乡镇列表
     */
    Page<TownResponse> getTowns(Pageable pageable);
    
    /**
     * 根据ID获取乡镇详情
     */
    TownResponse getTownById(Long id);
    
    /**
     * 获取热门乡镇
     */
    List<TownResponse> getPopularTowns();
    
    // ==================== 景点相关 ====================
    
    /**
     * 获取所有景点列表
     */
    List<AttractionResponse> getAllAttractions();
    
    /**
     * 分页获取景点列表
     */
    Page<AttractionResponse> getAttractions(Pageable pageable);
    
    /**
     * 根据ID获取景点详情
     */
    AttractionResponse getAttractionById(Long id);
    
    /**
     * 根据乡镇ID获取景点列表
     */
    List<AttractionResponse> getAttractionsByTownId(Long townId);
    
    /**
     * 根据类型获取景点列表
     */
    List<AttractionResponse> getAttractionsByType(String type);
    
    /**
     * 获取热门景点
     */
    List<AttractionResponse> getPopularAttractions();
    
    /**
     * 获取高评分景点
     */
    List<AttractionResponse> getHighRatedAttractions();
    
    // ==================== 特产相关 ====================
    
    /**
     * 获取所有特产列表
     */
    List<SpecialtyResponse> getAllSpecialties();
    
    /**
     * 分页获取特产列表
     */
    Page<SpecialtyResponse> getSpecialties(Pageable pageable);
    
    /**
     * 根据ID获取特产详情
     */
    SpecialtyResponse getSpecialtyById(Long id);
    
    /**
     * 根据乡镇ID获取特产列表
     */
    List<SpecialtyResponse> getSpecialtiesByTownId(Long townId);
    
    /**
     * 根据分类获取特产列表
     */
    List<SpecialtyResponse> getSpecialtiesByCategory(String category);
    
    /**
     * 获取热门特产
     */
    List<SpecialtyResponse> getPopularSpecialties();
    
    /**
     * 获取热销特产
     */
    List<SpecialtyResponse> getBestSellingSpecialties();
    
    // ==================== 搜索相关 ====================
    
    /**
     * 根据关键词搜索乡镇、景点、特产
     */
    TownCultureSearchResponse searchByKeyword(String keyword);
    
    /**
     * 综合搜索（支持分类筛选）
     */
    TownCultureSearchResponse search(String keyword, String type);
    
    // ==================== 轮播图相关 ====================
    
    /**
     * 获取所有轮播图列表
     */
    List<BannerResponse> getAllBanners();
    
    /**
     * 获取当前有效的轮播图列表
     */
    List<BannerResponse> getActiveBanners();
    
    /**
     * 根据ID获取轮播图详情
     */
    BannerResponse getBannerById(Long id);
    
    /**
     * 增加轮播图点击次数
     */
    void incrementBannerClickCount(Long id);
}
