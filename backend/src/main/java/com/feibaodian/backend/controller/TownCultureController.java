package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.*;
import com.feibaodian.backend.service.TownCultureService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 乡镇风采控制器
 */
@Slf4j
@RestController
@RequestMapping("/town-culture")
@RequiredArgsConstructor
public class TownCultureController {
    
    private final TownCultureService townCultureService;
    
    // ==================== 乡镇相关接口 ====================
    
    /**
     * 获取所有乡镇列表
     */
    @GetMapping("/towns")
    public ApiResponse<List<TownResponse>> getAllTowns() {
        try {
            List<TownResponse> towns = townCultureService.getAllTowns();
            return ApiResponse.success("获取乡镇列表成功", towns);
        } catch (Exception e) {
            log.error("获取乡镇列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 分页获取乡镇列表
     */
    @GetMapping("/towns/page")
    public ApiResponse<Page<TownResponse>> getTowns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<TownResponse> townPage = townCultureService.getTowns(pageable);
            return ApiResponse.success("获取乡镇列表成功", townPage);
        } catch (Exception e) {
            log.error("分页获取乡镇列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取乡镇详情
     */
    @GetMapping("/towns/{id}")
    public ApiResponse<TownResponse> getTownById(@PathVariable Long id) {
        try {
            TownResponse town = townCultureService.getTownById(id);
            return ApiResponse.success("获取乡镇详情成功", town);
        } catch (Exception e) {
            log.error("获取乡镇详情失败，ID：{}", id, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取热门乡镇
     */
    @GetMapping("/towns/popular")
    public ApiResponse<List<TownResponse>> getPopularTowns() {
        try {
            List<TownResponse> towns = townCultureService.getPopularTowns();
            return ApiResponse.success("获取热门乡镇成功", towns);
        } catch (Exception e) {
            log.error("获取热门乡镇失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 景点相关接口 ====================
    
    /**
     * 获取所有景点列表
     */
    @GetMapping("/attractions")
    public ApiResponse<List<AttractionResponse>> getAllAttractions() {
        try {
            List<AttractionResponse> attractions = townCultureService.getAllAttractions();
            return ApiResponse.success("获取景点列表成功", attractions);
        } catch (Exception e) {
            log.error("获取景点列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 分页获取景点列表
     */
    @GetMapping("/attractions/page")
    public ApiResponse<Page<AttractionResponse>> getAttractions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<AttractionResponse> attractionPage = townCultureService.getAttractions(pageable);
            return ApiResponse.success("获取景点列表成功", attractionPage);
        } catch (Exception e) {
            log.error("分页获取景点列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取景点详情
     */
    @GetMapping("/attractions/{id}")
    public ApiResponse<AttractionResponse> getAttractionById(@PathVariable Long id) {
        try {
            AttractionResponse attraction = townCultureService.getAttractionById(id);
            return ApiResponse.success("获取景点详情成功", attraction);
        } catch (Exception e) {
            log.error("获取景点详情失败，ID：{}", id, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据乡镇ID获取景点列表
     */
    @GetMapping("/attractions/town/{townId}")
    public ApiResponse<List<AttractionResponse>> getAttractionsByTownId(@PathVariable Long townId) {
        try {
            List<AttractionResponse> attractions = townCultureService.getAttractionsByTownId(townId);
            return ApiResponse.success("获取乡镇景点列表成功", attractions);
        } catch (Exception e) {
            log.error("根据乡镇ID获取景点列表失败，乡镇ID：{}", townId, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据类型获取景点列表
     */
    @GetMapping("/attractions/type/{type}")
    public ApiResponse<List<AttractionResponse>> getAttractionsByType(@PathVariable String type) {
        try {
            List<AttractionResponse> attractions = townCultureService.getAttractionsByType(type);
            return ApiResponse.success("获取景点列表成功", attractions);
        } catch (Exception e) {
            log.error("根据类型获取景点列表失败，类型：{}", type, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取热门景点
     */
    @GetMapping("/attractions/popular")
    public ApiResponse<List<AttractionResponse>> getPopularAttractions() {
        try {
            List<AttractionResponse> attractions = townCultureService.getPopularAttractions();
            return ApiResponse.success("获取热门景点成功", attractions);
        } catch (Exception e) {
            log.error("获取热门景点失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取高评分景点
     */
    @GetMapping("/attractions/high-rated")
    public ApiResponse<List<AttractionResponse>> getHighRatedAttractions() {
        try {
            List<AttractionResponse> attractions = townCultureService.getHighRatedAttractions();
            return ApiResponse.success("获取高评分景点成功", attractions);
        } catch (Exception e) {
            log.error("获取高评分景点失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 特产相关接口 ====================
    
    /**
     * 获取所有特产列表
     */
    @GetMapping("/specialties")
    public ApiResponse<List<SpecialtyResponse>> getAllSpecialties() {
        try {
            List<SpecialtyResponse> specialties = townCultureService.getAllSpecialties();
            return ApiResponse.success("获取特产列表成功", specialties);
        } catch (Exception e) {
            log.error("获取特产列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 分页获取特产列表
     */
    @GetMapping("/specialties/page")
    public ApiResponse<Page<SpecialtyResponse>> getSpecialties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SpecialtyResponse> specialtyPage = townCultureService.getSpecialties(pageable);
            return ApiResponse.success("获取特产列表成功", specialtyPage);
        } catch (Exception e) {
            log.error("分页获取特产列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取特产详情
     */
    @GetMapping("/specialties/{id}")
    public ApiResponse<SpecialtyResponse> getSpecialtyById(@PathVariable Long id) {
        try {
            SpecialtyResponse specialty = townCultureService.getSpecialtyById(id);
            return ApiResponse.success("获取特产详情成功", specialty);
        } catch (Exception e) {
            log.error("获取特产详情失败，ID：{}", id, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据乡镇ID获取特产列表
     */
    @GetMapping("/specialties/town/{townId}")
    public ApiResponse<List<SpecialtyResponse>> getSpecialtiesByTownId(@PathVariable Long townId) {
        try {
            List<SpecialtyResponse> specialties = townCultureService.getSpecialtiesByTownId(townId);
            return ApiResponse.success("获取乡镇特产列表成功", specialties);
        } catch (Exception e) {
            log.error("根据乡镇ID获取特产列表失败，乡镇ID：{}", townId, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据分类获取特产列表
     */
    @GetMapping("/specialties/category/{category}")
    public ApiResponse<List<SpecialtyResponse>> getSpecialtiesByCategory(@PathVariable String category) {
        try {
            List<SpecialtyResponse> specialties = townCultureService.getSpecialtiesByCategory(category);
            return ApiResponse.success("获取特产列表成功", specialties);
        } catch (Exception e) {
            log.error("根据分类获取特产列表失败，分类：{}", category, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取热门特产
     */
    @GetMapping("/specialties/popular")
    public ApiResponse<List<SpecialtyResponse>> getPopularSpecialties() {
        try {
            List<SpecialtyResponse> specialties = townCultureService.getPopularSpecialties();
            return ApiResponse.success("获取热门特产成功", specialties);
        } catch (Exception e) {
            log.error("获取热门特产失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取热销特产
     */
    @GetMapping("/specialties/best-selling")
    public ApiResponse<List<SpecialtyResponse>> getBestSellingSpecialties() {
        try {
            List<SpecialtyResponse> specialties = townCultureService.getBestSellingSpecialties();
            return ApiResponse.success("获取热销特产成功", specialties);
        } catch (Exception e) {
            log.error("获取热销特产失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 搜索相关接口 ====================
    
    /**
     * 根据关键词搜索乡镇、景点、特产
     */
    @GetMapping("/search")
    public ApiResponse<TownCultureSearchResponse> searchByKeyword(@RequestParam String keyword) {
        try {
            TownCultureSearchResponse searchResult = townCultureService.searchByKeyword(keyword);
            return ApiResponse.success("搜索完成", searchResult);
        } catch (Exception e) {
            log.error("搜索失败，关键词：{}", keyword, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 综合搜索（支持分类筛选）
     */
    @GetMapping("/search/advanced")
    public ApiResponse<TownCultureSearchResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type) {
        try {
            TownCultureSearchResponse searchResult = townCultureService.search(keyword, type);
            return ApiResponse.success("搜索完成", searchResult);
        } catch (Exception e) {
            log.error("综合搜索失败，关键词：{}，类型：{}", keyword, type, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 轮播图相关接口 ====================
    
    /**
     * 获取所有轮播图列表
     */
    @GetMapping("/banners")
    public ApiResponse<List<BannerResponse>> getAllBanners() {
        try {
            List<BannerResponse> banners = townCultureService.getAllBanners();
            return ApiResponse.success("获取轮播图列表成功", banners);
        } catch (Exception e) {
            log.error("获取轮播图列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取当前有效的轮播图列表
     */
    @GetMapping("/banners/active")
    public ApiResponse<List<BannerResponse>> getActiveBanners() {
        try {
            List<BannerResponse> banners = townCultureService.getActiveBanners();
            return ApiResponse.success("获取有效轮播图列表成功", banners);
        } catch (Exception e) {
            log.error("获取有效轮播图列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取轮播图详情
     */
    @GetMapping("/banners/{id}")
    public ApiResponse<BannerResponse> getBannerById(@PathVariable Long id) {
        try {
            BannerResponse banner = townCultureService.getBannerById(id);
            return ApiResponse.success("获取轮播图详情成功", banner);
        } catch (Exception e) {
            log.error("获取轮播图详情失败，ID：{}", id, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 增加轮播图点击次数
     */
    @PostMapping("/banners/{id}/click")
    public ApiResponse<String> incrementBannerClickCount(@PathVariable Long id) {
        try {
            townCultureService.incrementBannerClickCount(id);
            return ApiResponse.success("点击统计成功");
        } catch (Exception e) {
            log.error("轮播图点击统计失败，ID：{}", id, e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    // ==================== 统计相关接口 ====================
    
    /**
     * 获取乡镇风采数据统计
     */
    @GetMapping("/statistics")
    public ApiResponse<Object> getStatistics() {
        try {
            // 这里可以返回一些统计数据，比如乡镇数量、景点数量、特产数量等
            return ApiResponse.success("获取统计数据成功", null);
        } catch (Exception e) {
            log.error("获取统计数据失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
}
