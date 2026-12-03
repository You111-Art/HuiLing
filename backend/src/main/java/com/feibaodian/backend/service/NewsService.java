package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.News;
import com.feibaodian.backend.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NewsService {
    
    private final NewsRepository newsRepository;
    
    // 从现有资讯中选编；保留原分类、原文和详情页 ID。
    private static final java.util.List<String> RESIDENT_POLICIES = java.util.List.of(
            "安定区住房公积金个人贷款额度调整", "安定区中医院新院区正式开诊");
    private static final java.util.List<String> BUSINESS_POLICIES = java.util.List.of(
            "安定区出台支持中小企业发展十条措施", "安定区设立小微企业创业基金",
            "安定区马铃薯产业数字化发展规划发布");
    private static final java.util.List<String> POLICY_TITLES = java.util.stream.Stream.concat(
            RESIDENT_POLICIES.stream(), BUSINESS_POLICIES.stream()).toList();

    public Page<News> getPolicies(String category, String keyword, Pageable pageable) {
        return getPolicies(category, keyword, null, true, pageable);
    }

    public Page<News> getPolicies(String category, String keyword, News.NewsStatus status,
                                  boolean publicOnly, Pageable pageable) {
        java.util.List<String> titles = switch (category) {
            case "惠民政策" -> RESIDENT_POLICIES;
            case "惠企政策" -> BUSINESS_POLICIES;
            case "政策公告", "政策速递" -> POLICY_TITLES;
            default -> throw new IllegalArgumentException("未知政策分类");
        };
        return newsRepository.findPolicies(category, titles, keyword.trim(), publicOnly, status, pageable);
    }

    /**
     * 获取所有已发布新闻的分类列表（去重）
     */
    public java.util.List<String> getCategories() {
        return newsRepository.findDistinctCategories(POLICY_TITLES);
    }

    /**
     * 获取新闻列表
     */
    public Page<News> getNews(String keyword,
                             String category,
                             News.NewsStatus status,
                             Boolean important,
                             Pageable pageable) {
        return newsRepository.searchNews(keyword, POLICY_TITLES, category, status, important, pageable);
    }

    public Page<News> getAdminNews(String keyword, String category, String status, Pageable pageable) {
        return newsRepository.adminSearch(keyword, POLICY_TITLES, category, status, pageable);
    }
    
    /**
     * 获取已发布的新闻
     */
    public Page<News> getPublishedNews(Pageable pageable) {
        return newsRepository.findPublishedNews(LocalDateTime.now(), pageable);
    }
    
    /**
     * 获取重要新闻
     */
    public Page<News> getImportantNews(Pageable pageable) {
        return newsRepository.findImportantPublishedNews(LocalDateTime.now(), pageable);
    }
    
    /**
     * 获取最新新闻
     */
    public Page<News> getLatestNews(Pageable pageable) {
        return newsRepository.findLatestNews(pageable);
    }
    
    /**
     * 获取热门新闻
     */
    public Page<News> getHotNews(Pageable pageable) {
        return newsRepository.findHotNews(pageable);
    }
    
    /**
     * 根据分类获取新闻
     */
    public Page<News> getNewsByCategory(String category, Pageable pageable) {
        return newsRepository.findByCategory(category, pageable);
    }
    
    /**
     * 根据作者获取新闻
     */
    public Page<News> getNewsByAuthor(String author, Pageable pageable) {
        return newsRepository.findByAuthor(author, pageable);
    }
    
    /**
     * 根据来源获取新闻
     */
    public Page<News> getNewsBySource(String source, Pageable pageable) {
        return newsRepository.findBySource(source, pageable);
    }
    
    /**
     * 根据时间范围获取新闻
     */
    public Page<News> getNewsByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return newsRepository.findByPublishTimeBetween(startTime, endTime, pageable);
    }
    
    /**
     * 根据ID获取新闻详情
     */
    @Transactional
    public Optional<News> getNewsById(Long id) {
        Optional<News> news = newsRepository.findById(id)
                .filter(item -> item.getStatus() == News.NewsStatus.PUBLISHED)
                .filter(item -> item.getPublishTime() == null || !item.getPublishTime().isAfter(LocalDateTime.now()));
        if (news.isPresent()) {
            // 增加浏览次数
            newsRepository.incrementViewCount(id);
        }
        return news;
    }
    
    /**
     * 创建新闻
     */
    @Transactional
    public News createNews(News news) {
        news.setStatus(News.NewsStatus.DRAFT);
        news.setViewCount(0);
        news.setLikeCount(0);
        news.setCommentCount(0);
        news.setImportant(false);
        
        return newsRepository.save(news);
    }
    
    /**
     * 更新新闻
     */
    @Transactional
    public News updateNews(Long id, News updateData) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("新闻不存在"));
        
        // 更新允许修改的字段
        if (updateData.getTitle() != null) {
            news.setTitle(updateData.getTitle());
        }
        if (updateData.getSummary() != null) {
            news.setSummary(updateData.getSummary());
        }
        if (updateData.getContent() != null) {
            news.setContent(updateData.getContent());
        }
        if (updateData.getImage() != null) {
            news.setImage(updateData.getImage());
        }
        if (updateData.getImages() != null) {
            news.setImages(updateData.getImages());
        }
        if (updateData.getCategory() != null) {
            news.setCategory(updateData.getCategory());
        }
        if (updateData.getAuthor() != null) {
            news.setAuthor(updateData.getAuthor());
        }
        if (updateData.getSource() != null) {
            news.setSource(updateData.getSource());
        }
        if (updateData.getTags() != null) {
            news.setTags(updateData.getTags());
        }
        
        return newsRepository.save(news);
    }
    
    /**
     * 删除新闻
     */
    @Transactional
    public void deleteNews(Long id) {
        if (!newsRepository.existsById(id)) {
            throw new RuntimeException("新闻不存在");
        }
        newsRepository.deleteById(id);
    }
    
    /**
     * 发布新闻
     */
    @Transactional
    public News publishNews(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("新闻不存在"));
        
        news.setStatus(News.NewsStatus.PUBLISHED);
        news.setPublishTime(LocalDateTime.now());
        
        return newsRepository.save(news);
    }
    
    /**
     * 归档新闻
     */
    @Transactional
    public News archiveNews(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("新闻不存在"));
        
        news.setStatus(News.NewsStatus.ARCHIVED);
        return newsRepository.save(news);
    }
    
    /**
     * 设置新闻重要性
     */
    @Transactional
    public News setNewsImportant(Long id, boolean important) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("新闻不存在"));
        
        news.setImportant(important);
        return newsRepository.save(news);
    }
    
    /**
     * 点赞新闻
     */
    @Transactional
    public void likeNews(Long id) {
        newsRepository.incrementLikeCount(id);
    }
    
    /**
     * 取消点赞新闻
     */
    @Transactional
    public void unlikeNews(Long id) {
        newsRepository.decrementLikeCount(id);
    }
    
    /**
     * 增加评论数
     */
    @Transactional
    public void incrementCommentCount(Long id) {
        newsRepository.incrementCommentCount(id);
    }
    
    /**
     * 减少评论数
     */
    @Transactional
    public void decrementCommentCount(Long id) {
        newsRepository.decrementCommentCount(id);
    }
}
