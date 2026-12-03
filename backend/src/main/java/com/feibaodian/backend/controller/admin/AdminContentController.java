package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.*;
import com.feibaodian.backend.service.NewsService;
import com.feibaodian.backend.service.NewsPageSettingsService;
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
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminContentController {

    private final HomeBannerRepository homeBannerRepository;
    private final NewsService newsService;
    private final NewsRepository newsRepository;
    private final NewsPageSettingsService newsSettings;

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
            Page<News> result = newsService.getAdminNews(keyword, category, status, pageable);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询新闻列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/news")
    public ApiResponse<News> createNews(@RequestBody News news, @RequestParam(defaultValue = "false") boolean policy) {
        try {
            if (!newsSettings.acceptsCategory(news.getCategory(), policy)) return ApiResponse.error("请选择已有分类");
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
        private List<SupplementBlock> supplement;
        private String image;
        private String category;
        private String author;
        private String source;
        private News.NewsStatus status;
        private Boolean important;
        private LocalDateTime publishTime;
    }

    @PutMapping("/news/{id}")
    public ApiResponse<News> updateNews(@PathVariable Long id, @RequestBody NewsUpdate body,
                                        @RequestParam(defaultValue = "false") boolean policy) {
        try {
            News news = newsRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("新闻不存在"));
            if (body.getCategory() != null && !body.getCategory().equals(news.getCategory())
                    && !newsSettings.acceptsCategory(body.getCategory(), policy)) return ApiResponse.error("请选择已有分类");
            if (body.getTitle() != null) news.setTitle(body.getTitle());
            if (body.getSummary() != null) news.setSummary(body.getSummary());
            if (body.getContent() != null) news.setContent(body.getContent());
            if (body.getSupplement() != null) news.setSupplement(body.getSupplement());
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

}
