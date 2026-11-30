package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.*;
import com.feibaodian.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * 乡镇文化管理 Admin CRUD（任务 6.2）
 * /admin/town-culture/**
 */
@Slf4j
@RequestMapping("/admin/town-culture")
@RequiredArgsConstructor
public class AdminTownCultureController {

    private final TownRepository townRepository;
    private final AttractionRepository attractionRepository;
    private final SpecialtyRepository specialtyRepository;
    private final TownCultureBannerRepository bannerRepository;

    // ==================== Town ====================

    @GetMapping("/towns")
    public ApiResponse<Page<Town>> listTowns(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "sortOrder"));
            Page<Town> result = townRepository.adminSearch(keyword, status, pageable);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询乡镇列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/towns/all")
    public ApiResponse<java.util.List<Town>> listAllTown() {
        return ApiResponse.success(townRepository.findAll(Sort.by(Sort.Order.desc("sortOrder"), Sort.Order.asc("id"))));
    }

    @PostMapping("/towns")
    public ApiResponse<Town> createTown(@RequestBody Town town) {
        try {
            return ApiResponse.success("创建成功", townRepository.save(town));
        } catch (Exception e) {
            log.error("创建乡镇失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/towns/{id}")
    public ApiResponse<Town> updateTown(@PathVariable Long id, @RequestBody Town body) {
        try {
            Town town = townRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("乡镇不存在"));
            if (body.getName() != null) town.setName(body.getName());
            if (body.getShortDesc() != null) town.setShortDesc(body.getShortDesc());
            if (body.getDescription() != null) town.setDescription(body.getDescription());
            if (body.getImage() != null) town.setImage(body.getImage());
            if (body.getImages() != null) town.setImages(body.getImages());
            if (body.getLocation() != null) town.setLocation(body.getLocation());
            if (body.getContactPhone() != null) town.setContactPhone(body.getContactPhone());
            if (body.getContactAddress() != null) town.setContactAddress(body.getContactAddress());
            if (body.getFeatures() != null) town.setFeatures(body.getFeatures());
            if (body.getAttractions() != null) town.setAttractions(body.getAttractions());
            if (body.getSpecialties() != null) town.setSpecialties(body.getSpecialties());
            if (body.getCoordinates() != null) town.setCoordinates(body.getCoordinates());
            town.setArea(body.getArea());
            town.setPopulation(body.getPopulation());
            if (body.getIndustry() != null) town.setIndustry(body.getIndustry());
            if (body.getStatus() != null) town.setStatus(body.getStatus());
            if (body.getSortOrder() != null) town.setSortOrder(body.getSortOrder());
            return ApiResponse.success("更新成功", townRepository.save(town));
        } catch (Exception e) {
            log.error("更新乡镇失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/towns/{id}")
    public ApiResponse<Void> deleteTown(@PathVariable Long id) {
        try {
            // 检查是否有景点或特产引用
            long attractionCount = attractionRepository.countByTownId(id);
            long specialtyCount = specialtyRepository.countByTownId(id);
            if (attractionCount > 0 || specialtyCount > 0) {
                return ApiResponse.error(
                        "该乡镇下存在 " + attractionCount + " 个景点、" + specialtyCount +
                        " 个特产，请先删除或迁移后再删除乡镇");
            }
            townRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除乡镇失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== Attraction ====================

    @GetMapping("/attractions/all")
    public ApiResponse<java.util.List<Attraction>> listAllAttraction() {
        return ApiResponse.success(attractionRepository.findAll(Sort.by(Sort.Order.desc("sortOrder"), Sort.Order.asc("id"))));
    }

    @PostMapping("/attractions")
    public ApiResponse<Attraction> createAttraction(@RequestBody Attraction attraction) {
        try {
            return ApiResponse.success("创建成功", attractionRepository.save(attraction));
        } catch (Exception e) {
            log.error("创建景点失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/attractions/{id}")
    public ApiResponse<Attraction> updateAttraction(@PathVariable Long id, @RequestBody Attraction body) {
        try {
            Attraction attraction = attractionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("景点不存在"));
            if (body.getName() != null) attraction.setName(body.getName());
            if (body.getTownId() != null) attraction.setTownId(body.getTownId());
            if (body.getShortDesc() != null) attraction.setShortDesc(body.getShortDesc());
            if (body.getDescription() != null) attraction.setDescription(body.getDescription());
            if (body.getImage() != null) attraction.setImage(body.getImage());
            if (body.getType() != null) attraction.setType(body.getType());
            if (body.getLocation() != null) attraction.setLocation(body.getLocation());
            if (body.getOpenTime() != null) attraction.setOpenTime(body.getOpenTime());
            if (body.getTicket() != null) attraction.setTicket(body.getTicket());
            if (body.getImages() != null) attraction.setImages(body.getImages());
            if (body.getFeatures() != null) attraction.setFeatures(body.getFeatures());
            if (body.getCoordinates() != null) attraction.setCoordinates(body.getCoordinates());
            if (body.getRating() != null) attraction.setRating(body.getRating());
            if (body.getBestSeason() != null) attraction.setBestSeason(body.getBestSeason());
            if (body.getFacilities() != null) attraction.setFacilities(body.getFacilities());
            if (body.getWebsite() != null) attraction.setWebsite(body.getWebsite());
            if (body.getContactPhone() != null) attraction.setContactPhone(body.getContactPhone());
            if (body.getStatus() != null) attraction.setStatus(body.getStatus());
            if (body.getSortOrder() != null) attraction.setSortOrder(body.getSortOrder());
            return ApiResponse.success("更新成功", attractionRepository.save(attraction));
        } catch (Exception e) {
            log.error("更新景点失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/attractions/{id}")
    public ApiResponse<Void> deleteAttraction(@PathVariable Long id) {
        try {
            attractionRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除景点失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== Specialty ====================

    @GetMapping("/specialties/all")
    public ApiResponse<java.util.List<Specialty>> listAllSpecialty() {
        return ApiResponse.success(specialtyRepository.findAll(Sort.by(Sort.Order.desc("sortOrder"), Sort.Order.asc("id"))));
    }

    @PostMapping("/specialties")
    public ApiResponse<Specialty> createSpecialty(@RequestBody Specialty specialty) {
        try {
            return ApiResponse.success("创建成功", specialtyRepository.save(specialty));
        } catch (Exception e) {
            log.error("创建特产失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/specialties/{id}")
    public ApiResponse<Specialty> updateSpecialty(@PathVariable Long id, @RequestBody Specialty body) {
        try {
            Specialty specialty = specialtyRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("特产不存在"));
            if (body.getName() != null) specialty.setName(body.getName());
            if (body.getTownId() != null) specialty.setTownId(body.getTownId());
            if (body.getShortDesc() != null) specialty.setShortDesc(body.getShortDesc());
            if (body.getDescription() != null) specialty.setDescription(body.getDescription());
            if (body.getImage() != null) specialty.setImage(body.getImage());
            if (body.getCategory() != null) specialty.setCategory(body.getCategory());
            if (body.getPrice() != null) specialty.setPrice(body.getPrice());
            if (body.getImages() != null) specialty.setImages(body.getImages());
            if (body.getFeatures() != null) specialty.setFeatures(body.getFeatures());
            if (body.getCertification() != null) specialty.setCertification(body.getCertification());
            if (body.getStorageMethod() != null) specialty.setStorageMethod(body.getStorageMethod());
            if (body.getProductionProcess() != null) specialty.setProductionProcess(body.getProductionProcess());
            if (body.getPurchaseChannels() != null) specialty.setPurchaseChannels(body.getPurchaseChannels());
            if (body.getContactPhone() != null) specialty.setContactPhone(body.getContactPhone());
            if (body.getNutritionalValue() != null) specialty.setNutritionalValue(body.getNutritionalValue());
            if (body.getSeason() != null) specialty.setSeason(body.getSeason());
            if (body.getOrigin() != null) specialty.setOrigin(body.getOrigin());
            if (body.getStatus() != null) specialty.setStatus(body.getStatus());
            if (body.getSortOrder() != null) specialty.setSortOrder(body.getSortOrder());
            return ApiResponse.success("更新成功", specialtyRepository.save(specialty));
        } catch (Exception e) {
            log.error("更新特产失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/specialties/{id}")
    public ApiResponse<Void> deleteSpecialty(@PathVariable Long id) {
        try {
            specialtyRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除特产失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== TownCultureBanner ====================

    @GetMapping("/banners/all")
    public ApiResponse<java.util.List<TownCultureBanner>> listAllTownBanner() {
        return ApiResponse.success(bannerRepository.findAll(Sort.by(Sort.Order.desc("sortOrder"), Sort.Order.asc("id"))));
    }

    @PostMapping("/banners")
    public ApiResponse<TownCultureBanner> createBanner(@RequestBody TownCultureBanner banner) {
        try {
            return ApiResponse.success("创建成功", bannerRepository.save(banner));
        } catch (Exception e) {
            log.error("创建文化轮播图失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/banners/{id}")
    public ApiResponse<TownCultureBanner> updateBanner(@PathVariable Long id, @RequestBody TownCultureBanner body) {
        try {
            TownCultureBanner banner = bannerRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("轮播图不存在"));
            if (body.getTitle() != null) banner.setTitle(body.getTitle());
            if (body.getSubtitle() != null) banner.setSubtitle(body.getSubtitle());
            if (body.getImage() != null) banner.setImage(body.getImage());
            if (body.getLinkType() != null) banner.setLinkType(body.getLinkType());
            banner.setTargetId(body.getTargetId());
            if (body.getExternalUrl() != null) banner.setExternalUrl(body.getExternalUrl());
            if (body.getBackgroundColor() != null) banner.setBackgroundColor(body.getBackgroundColor());
            if (body.getTextColor() != null) banner.setTextColor(body.getTextColor());
            if (body.getPosition() != null) banner.setPosition(body.getPosition());
            if (body.getDescription() != null) banner.setDescription(body.getDescription());
            if (body.getStatus() != null) banner.setStatus(body.getStatus());
            if (body.getSortOrder() != null) banner.setSortOrder(body.getSortOrder());
            banner.setStartTime(body.getStartTime());
            banner.setEndTime(body.getEndTime());
            return ApiResponse.success("更新成功", bannerRepository.save(banner));
        } catch (Exception e) {
            log.error("更新文化轮播图失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/banners/{id}")
    public ApiResponse<Void> deleteBanner(@PathVariable Long id) {
        try {
            bannerRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除文化轮播图失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }
}
