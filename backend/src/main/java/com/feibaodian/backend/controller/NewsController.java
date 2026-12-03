package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.News;
import com.feibaodian.backend.service.NewsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/news")
@RequiredArgsConstructor
public class NewsController {
    
    private final NewsService newsService;
    
    @GetMapping("/policies")
    public ApiResponse<Page<News>> getPolicies(
            @RequestParam(defaultValue = "政策速递") String category,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime", "id"));
        return ApiResponse.success(newsService.getPolicies(category, keyword, pageable));
    }

    /**
     * 获取新闻分类列表（从已发布新闻中动态提取）
     */
    @GetMapping("/categories")
    public ApiResponse<java.util.List<String>> getCategories() {
        try {
            java.util.List<String> categories = newsService.getCategories();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取新闻分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取新闻分类失败: " + e.getMessage());
        }
    }

    /**
     * 获取新闻列表
     */
    @GetMapping
    public ApiResponse<Page<News>> getNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) News.NewsStatus status,
            @RequestParam(required = false) Boolean important,
            @RequestParam(defaultValue = "false") boolean pinnedFirst,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            if (pinnedFirst) {
                sort = JpaSort.unsafe(Sort.Direction.DESC, "coalesce(n.important, false)")
                        .and(sort).and(Sort.by(Sort.Order.desc("id")));
            }
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<News> news = newsService.getNews(keyword, category, status, important, pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("获取新闻列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取新闻列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取已发布的新闻
     */
    @GetMapping("/published")
    public ApiResponse<Page<News>> getPublishedNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<News> news = newsService.getPublishedNews(pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("获取已发布新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取已发布新闻失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取重要新闻
     */
    @GetMapping("/important")
    public ApiResponse<Page<News>> getImportantNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<News> news = newsService.getImportantNews(pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("获取重要新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取重要新闻失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取最新新闻
     */
    @GetMapping("/latest")
    public ApiResponse<Page<News>> getLatestNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<News> news = newsService.getLatestNews(pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("获取最新新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取最新新闻失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取热门新闻
     */
    @GetMapping("/hot")
    public ApiResponse<Page<News>> getHotNews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<News> news = newsService.getHotNews(pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("获取热门新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取热门新闻失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据分类获取新闻
     */
    @GetMapping("/category/{category}")
    public ApiResponse<Page<News>> getNewsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<News> news = newsService.getNewsByCategory(category, pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("按分类获取新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("按分类获取新闻失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据作者获取新闻
     */
    @GetMapping("/author/{author}")
    public ApiResponse<Page<News>> getNewsByAuthor(
            @PathVariable String author,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<News> news = newsService.getNewsByAuthor(author, pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("按作者获取新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("按作者获取新闻失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据时间范围获取新闻
     */
    @GetMapping("/time-range")
    public ApiResponse<Page<News>> getNewsByTimeRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<News> news = newsService.getNewsByTimeRange(startTime, endTime, pageable);
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("按时间范围获取新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("按时间范围获取新闻失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取新闻详情
     */
    @GetMapping("/{id:[0-9]+}")
    public ApiResponse<News> getNewsById(@PathVariable Long id) {
        try {
            News news = newsService.getNewsById(id)
                    .orElseThrow(() -> new RuntimeException("新闻不存在"));
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("获取新闻详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取新闻详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 点赞新闻
     */
    @PostMapping("/{id}/like")
    public ApiResponse<Void> likeNews(@PathVariable Long id) {
        try {
            newsService.likeNews(id);
            return ApiResponse.success("点赞成功", null);
        } catch (Exception e) {
            log.error("点赞新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("点赞失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消点赞新闻
     */
    @DeleteMapping("/{id}/like")
    public ApiResponse<Void> unlikeNews(@PathVariable Long id) {
        try {
            newsService.unlikeNews(id);
            return ApiResponse.success("取消点赞成功", null);
        } catch (Exception e) {
            log.error("取消点赞新闻失败: {}", e.getMessage(), e);
            return ApiResponse.error("取消点赞失败: " + e.getMessage());
        }
    }
}
