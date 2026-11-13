package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.*;
import com.feibaodian.backend.service.NewsService;
import com.feibaodian.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 内容管理 Admin CRUD 接口（任务 6.2）
 *
 * 覆盖模块：
 *   HomeBanner    — /admin/home/banners
 *   News          — /admin/news
 *   InsuranceProduct — /admin/insurance/products
 *   FraudCategory — /admin/anti-fraud/categories
 *   FraudCase     — /admin/anti-fraud/cases
 *   FraudTip      — /admin/anti-fraud/tips
 *
 * 乡镇文化（Town/Attraction/Specialty/TownCultureBanner）和
 * 家政（Company/Category/Staff）的写入接口见 AdminTownCultureController、AdminHousekeepingController
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminContentController {

    private final HomeBannerRepository homeBannerRepository;
    private final NewsService newsService;
    private final NewsRepository newsRepository;
    private final InsuranceProductRepository insuranceProductRepository;
    private final FraudCategoryRepository fraudCategoryRepository;
    private final FraudCaseRepository fraudCaseRepository;
    private final FraudTipRepository fraudTipRepository;

    // ==================== HomeBanner ====================

    @GetMapping("/home/banners")
    public ApiResponse<List<HomeBanner>> listBanners() {
        return ApiResponse.success(
                homeBannerRepository.findAll(Sort.by(Sort.Direction.DESC, "sortOrder")));
    }

    @PostMapping("/home/banners")
    public ApiResponse<HomeBanner> createBanner(@RequestBody HomeBanner banner) {
        try {
            HomeBanner saved = homeBannerRepository.save(banner);
            log.info("创建轮播图: id={}, title={}", saved.getId(), saved.getTitle());
            return ApiResponse.success("创建成功", saved);
        } catch (Exception e) {
            log.error("创建轮播图失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/home/banners/{id}")
    public ApiResponse<HomeBanner> updateBanner(@PathVariable Long id, @RequestBody HomeBanner body) {
        try {
            HomeBanner banner = homeBannerRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("轮播图不存在"));
            if (body.getTitle() != null) banner.setTitle(body.getTitle());
            if (body.getImage() != null) banner.setImage(body.getImage());
            if (body.getLinkUrl() != null) banner.setLinkUrl(body.getLinkUrl());
            if (body.getStatus() != null) banner.setStatus(body.getStatus());
            if (body.getSortOrder() != null) banner.setSortOrder(body.getSortOrder());
            HomeBanner saved = homeBannerRepository.save(banner);
            return ApiResponse.success("更新成功", saved);
        } catch (Exception e) {
            log.error("更新轮播图失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/home/banners/{id}")
    public ApiResponse<Void> deleteBanner(@PathVariable Long id) {
        try {
            homeBannerRepository.deleteById(id);
            log.info("删除轮播图: id={}", id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除轮播图失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== News ====================

    @GetMapping("/policies")
    public ApiResponse<Page<News>> listPolicies(
            @RequestParam(defaultValue = "政策速递") String category,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) News.NewsStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return ApiResponse.success(newsService.getPolicies(category, keyword, status, false, pageable));
    }

    @GetMapping("/news")
    public ApiResponse<Page<News>> listNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<News> result = newsRepository.adminSearch(keyword, category, status, pageable);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询新闻列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/news")
    public ApiResponse<News> createNews(@RequestBody News news) {
        try {
            if (news.getStatus() == News.NewsStatus.PUBLISHED && news.getPublishTime() == null) {
                news.setPublishTime(LocalDateTime.now());
            }
            News saved = newsRepository.save(news);
            log.info("创建新闻: id={}, title={}", saved.getId(), saved.getTitle());
            return ApiResponse.success("创建成功", saved);
        } catch (Exception e) {
            log.error("创建新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @lombok.Getter
    @lombok.Setter
    public static class NewsUpdate {
        private String title;
        private String summary;
        private String content;
        private String image;
        private String category;
        private String author;
        private String source;
        private News.NewsStatus status;
        private Boolean important;
        private LocalDateTime publishTime;
    }

    @PutMapping("/news/{id}")
    public ApiResponse<News> updateNews(@PathVariable Long id, @RequestBody NewsUpdate body) {
        try {
            News news = newsRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("新闻不存在"));
            if (body.getTitle() != null) news.setTitle(body.getTitle());
            if (body.getSummary() != null) news.setSummary(body.getSummary());
            if (body.getContent() != null) news.setContent(body.getContent());
            if (body.getImage() != null) news.setImage(body.getImage());
            if (body.getCategory() != null) news.setCategory(body.getCategory());
            if (body.getAuthor() != null) news.setAuthor(body.getAuthor());
            if (body.getSource() != null) news.setSource(body.getSource());
            if (body.getStatus() != null) {
                news.setStatus(body.getStatus());
                if (body.getStatus() == News.NewsStatus.PUBLISHED && news.getPublishTime() == null) {
                    news.setPublishTime(LocalDateTime.now());
                }
            }
            if (body.getImportant() != null) news.setImportant(body.getImportant());
            if (body.getPublishTime() != null) news.setPublishTime(body.getPublishTime());
            News saved = newsRepository.save(news);
            return ApiResponse.success("更新成功", saved);
        } catch (Exception e) {
            log.error("更新新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/news/{id}")
    public ApiResponse<Void> deleteNews(@PathVariable Long id) {
        try {
            newsRepository.deleteById(id);
            log.info("删除新闻: id={}", id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== InsuranceProduct ====================

    @PostMapping("/insurance/products")
    public ApiResponse<InsuranceProduct> createProduct(@RequestBody InsuranceProduct product) {
        try {
            InsuranceProduct saved = insuranceProductRepository.save(product);
            log.info("创建保险产品: id={}, name={}", saved.getId(), saved.getName());
            return ApiResponse.success("创建成功", saved);
        } catch (Exception e) {
            log.error("创建保险产品失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/insurance/products/{id}")
    public ApiResponse<InsuranceProduct> updateProduct(@PathVariable Long id, @RequestBody InsuranceProduct body) {
        try {
            InsuranceProduct product = insuranceProductRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("保险产品不存在"));
            if (body.getName() != null) product.setName(body.getName());
            if (body.getShortDesc() != null) product.setShortDesc(body.getShortDesc());
            if (body.getDescription() != null) product.setDescription(body.getDescription());
            if (body.getImage() != null) product.setImage(body.getImage());
            if (body.getCategory() != null) product.setCategory(body.getCategory());
            if (body.getInsurer() != null) product.setInsurer(body.getInsurer());
            if (body.getPremiumRate() != null) product.setPremiumRate(body.getPremiumRate());
            if (body.getStatus() != null) product.setStatus(body.getStatus());
            if (body.getSortOrder() != null) product.setSortOrder(body.getSortOrder());
            InsuranceProduct saved = insuranceProductRepository.save(product);
            return ApiResponse.success("更新成功", saved);
        } catch (Exception e) {
            log.error("更新保险产品失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/insurance/products/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id) {
        try {
            insuranceProductRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除保险产品失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== FraudCategory ====================

    @PostMapping("/anti-fraud/categories")
    public ApiResponse<FraudCategory> createFraudCategory(@RequestBody FraudCategory category) {
        try {
            FraudCategory saved = fraudCategoryRepository.save(category);
            return ApiResponse.success("创建成功", saved);
        } catch (Exception e) {
            log.error("创建诈骗分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/anti-fraud/categories/{id}")
    public ApiResponse<FraudCategory> updateFraudCategory(@PathVariable Long id, @RequestBody FraudCategory body) {
        try {
            FraudCategory category = fraudCategoryRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            if (body.getName() != null) category.setName(body.getName());
            if (body.getDescription() != null) category.setDescription(body.getDescription());
            if (body.getRiskLevel() != null) category.setRiskLevel(body.getRiskLevel());
            if (body.getKeywords() != null) category.setKeywords(body.getKeywords());
            if (body.getSortOrder() != null) category.setSortOrder(body.getSortOrder());
            if (body.getIsActive() != null) category.setIsActive(body.getIsActive());
            return ApiResponse.success("更新成功", fraudCategoryRepository.save(category));
        } catch (Exception e) {
            log.error("更新诈骗分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/anti-fraud/categories/{id}")
    public ApiResponse<Void> deleteFraudCategory(@PathVariable Long id) {
        try {
            // 检查是否有案例引用此分类
            long caseCount = fraudCaseRepository.countByFraudType(
                    fraudCategoryRepository.findById(id).map(FraudCategory::getName).orElse(""));
            if (caseCount > 0) {
                return ApiResponse.error("该分类下存在 " + caseCount + " 个案例，请先删除或迁移案例后再删除分类");
            }
            fraudCategoryRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除诈骗分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== FraudCase ====================

    @PostMapping("/anti-fraud/cases")
    public ApiResponse<FraudCase> createFraudCase(@RequestBody FraudCase fraudCase) {
        try {
            FraudCase saved = fraudCaseRepository.save(fraudCase);
            return ApiResponse.success("创建成功", saved);
        } catch (Exception e) {
            log.error("创建诈骗案例失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/anti-fraud/cases/{id}")
    public ApiResponse<FraudCase> updateFraudCase(@PathVariable Long id, @RequestBody FraudCase body) {
        try {
            FraudCase fraudCase = fraudCaseRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("案例不存在"));
            if (body.getTitle() != null) fraudCase.setTitle(body.getTitle());
            if (body.getFraudType() != null) fraudCase.setFraudType(body.getFraudType());
            if (body.getSummary() != null) fraudCase.setSummary(body.getSummary());
            if (body.getAmount() != null) fraudCase.setAmount(body.getAmount());
            if (body.getLocation() != null) fraudCase.setLocation(body.getLocation());
            if (body.getCaseDate() != null) fraudCase.setCaseDate(body.getCaseDate());
            if (body.getRiskLevel() != null) fraudCase.setRiskLevel(body.getRiskLevel());
            if (body.getTags() != null) fraudCase.setTags(body.getTags());
            if (body.getProcess() != null) fraudCase.setProcess(body.getProcess());
            if (body.getPrevention() != null) fraudCase.setPrevention(body.getPrevention());
            if (body.getWarning() != null) fraudCase.setWarning(body.getWarning());
            if (body.getIsActive() != null) fraudCase.setIsActive(body.getIsActive());
            return ApiResponse.success("更新成功", fraudCaseRepository.save(fraudCase));
        } catch (Exception e) {
            log.error("更新诈骗案例失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/anti-fraud/cases/{id}")
    public ApiResponse<Void> deleteFraudCase(@PathVariable Long id) {
        try {
            fraudCaseRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除诈骗案例失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== FraudTip ====================

    @PostMapping("/anti-fraud/tips")
    public ApiResponse<FraudTip> createFraudTip(@RequestBody FraudTip tip) {
        try {
            return ApiResponse.success("创建成功", fraudTipRepository.save(tip));
        } catch (Exception e) {
            log.error("创建防骗技巧失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/anti-fraud/tips/{id}")
    public ApiResponse<FraudTip> updateFraudTip(@PathVariable Long id, @RequestBody FraudTip body) {
        try {
            FraudTip tip = fraudTipRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("技巧不存在"));
            if (body.getTitle() != null) tip.setTitle(body.getTitle());
            if (body.getCategory() != null) tip.setCategory(body.getCategory());
            if (body.getDescription() != null) tip.setDescription(body.getDescription());
            if (body.getIcon() != null) tip.setIcon(body.getIcon());
            if (body.getRiskLevel() != null) tip.setRiskLevel(body.getRiskLevel());
            if (body.getDetails() != null) tip.setDetails(body.getDetails());
            if (body.getExamples() != null) tip.setExamples(body.getExamples());
            if (body.getSortOrder() != null) tip.setSortOrder(body.getSortOrder());
            if (body.getIsActive() != null) tip.setIsActive(body.getIsActive());
            return ApiResponse.success("更新成功", fraudTipRepository.save(tip));
        } catch (Exception e) {
            log.error("更新防骗技巧失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/anti-fraud/tips/{id}")
    public ApiResponse<Void> deleteFraudTip(@PathVariable Long id) {
        try {
            fraudTipRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除防骗技巧失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }
}
