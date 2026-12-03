package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {
    
    String VISIBLE = "n.status = 'PUBLISHED' AND (n.publishTime IS NULL OR n.publishTime <= CURRENT_TIMESTAMP)";
    String NON_POLICY_CATEGORY = "n.category NOT IN ('政策速递', '政策公告', '惠民政策', '惠企政策')";
    String NEWS_ONLY = NON_POLICY_CATEGORY + " AND n.title NOT IN :policyTitles";

    @Query("SELECT n FROM News n WHERE " +
           "(:publicOnly = false OR (" + VISIBLE + ")) AND " +
           "(:status IS NULL OR n.status = :status) AND " +
           "(n.category = :category OR " +
           "(:category = '政策公告' AND n.category = '政策速递') OR " +
           "(:category = '政策速递' AND n.category IN ('政策公告', '惠民政策', '惠企政策')) OR " +
           "(:category <> '政策公告' AND " + NON_POLICY_CATEGORY + " AND n.title IN :titles)) AND " +
           "(:keyword = '' OR n.title LIKE %:keyword% OR n.summary LIKE %:keyword% OR n.content LIKE %:keyword%)")
    Page<News> findPolicies(@Param("category") String category, @Param("titles") java.util.List<String> titles,
                            @Param("keyword") String keyword, @Param("publicOnly") boolean publicOnly,
                            @Param("status") News.NewsStatus status, Pageable pageable);

    /**
     * 获取所有已发布新闻的分类（去重，按名称排序）
     */
    @Query("SELECT DISTINCT n.category FROM News n WHERE " + VISIBLE + " AND " + NEWS_ONLY + " ORDER BY n.category")
    java.util.List<String> findDistinctCategories(@Param("policyTitles") java.util.List<String> policyTitles);

    /**
     * 根据分类查找新闻
     */
    @Query("SELECT n FROM News n WHERE " + VISIBLE + " AND n.category = :category")
    Page<News> findByCategory(@Param("category") String category, Pageable pageable);
    
    /**
     * 根据状态查找新闻
     */
    Page<News> findByStatus(News.NewsStatus status, Pageable pageable);
    
    /**
     * 根据重要性查找新闻
     */
    Page<News> findByImportant(Boolean important, Pageable pageable);
    
    /**
     * 根据标题模糊查询
     */
    @Query("SELECT n FROM News n WHERE n.title LIKE %:title%")
    Page<News> findByTitleContaining(@Param("title") String title, Pageable pageable);
    
    /**
     * 根据作者查找新闻
     */
    @Query("SELECT n FROM News n WHERE " + VISIBLE + " AND n.author = :author")
    Page<News> findByAuthor(@Param("author") String author, Pageable pageable);
    
    /**
     * 根据来源查找新闻
     */
    @Query("SELECT n FROM News n WHERE " + VISIBLE + " AND n.source = :source")
    Page<News> findBySource(@Param("source") String source, Pageable pageable);
    
    /**
     * 查找已发布的新闻
     */
    @Query("SELECT n FROM News n WHERE n.status = 'PUBLISHED' AND n.publishTime <= :now ORDER BY n.publishTime DESC")
    Page<News> findPublishedNews(@Param("now") LocalDateTime now, Pageable pageable);
    
    /**
     * 查找重要且已发布的新闻
     */
    @Query("SELECT n FROM News n WHERE n.status = 'PUBLISHED' AND n.important = true AND n.publishTime <= :now ORDER BY n.publishTime DESC")
    Page<News> findImportantPublishedNews(@Param("now") LocalDateTime now, Pageable pageable);
    
    /**
     * 根据发布时间范围查找新闻
     */
    @Query("SELECT n FROM News n WHERE n.status = 'PUBLISHED' AND n.publishTime BETWEEN :startTime AND :endTime")
    Page<News> findByPublishTimeBetween(@Param("startTime") LocalDateTime startTime,
                                       @Param("endTime") LocalDateTime endTime,
                                       Pageable pageable);
    
    /**
     * 综合搜索新闻
     */
    @Query("SELECT n FROM News n WHERE " + VISIBLE + " AND " + NEWS_ONLY + " AND " +
           "(:keyword IS NULL OR n.title LIKE %:keyword% OR n.content LIKE %:keyword% OR n.summary LIKE %:keyword%) AND " +
           "(:category IS NULL OR n.category = :category) AND " +
           "(:status IS NULL OR n.status = :status) AND " +
           "(:important IS NULL OR n.important = :important)")
    Page<News> searchNews(@Param("keyword") String keyword,
                          @Param("policyTitles") java.util.List<String> policyTitles,
                          @Param("category") String category,
                          @Param("status") News.NewsStatus status,
                          @Param("important") Boolean important,
                          Pageable pageable);
    
    /**
     * 增加浏览次数
     */
    @Modifying
    @Query("UPDATE News n SET n.viewCount = n.viewCount + 1 WHERE n.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    /**
     * 增加点赞次数
     */
    @Modifying
    @Query("UPDATE News n SET n.likeCount = n.likeCount + 1 WHERE n.id = :id")
    void incrementLikeCount(@Param("id") Long id);
    
    /**
     * 减少点赞次数
     */
    @Modifying
    @Query("UPDATE News n SET n.likeCount = n.likeCount - 1 WHERE n.id = :id AND n.likeCount > 0")
    void decrementLikeCount(@Param("id") Long id);
    
    /**
     * 增加评论次数
     */
    @Modifying
    @Query("UPDATE News n SET n.commentCount = n.commentCount + 1 WHERE n.id = :id")
    void incrementCommentCount(@Param("id") Long id);
    
    /**
     * 减少评论次数
     */
    @Modifying
    @Query("UPDATE News n SET n.commentCount = n.commentCount - 1 WHERE n.id = :id AND n.commentCount > 0")
    void decrementCommentCount(@Param("id") Long id);
    
    /**
     * 获取热门新闻（按浏览量排序）
     */
    @Query("SELECT n FROM News n WHERE " + VISIBLE + " ORDER BY n.viewCount DESC")
    Page<News> findHotNews(Pageable pageable);
    
    /**
     * 获取最新新闻
     */
    @Query("SELECT n FROM News n WHERE " + VISIBLE + " ORDER BY n.publishTime DESC")
    Page<News> findLatestNews(Pageable pageable);

    /**
     * 管理员综合搜索（支持关键字、分类、状态字符串）
     */
    @Query("SELECT n FROM News n WHERE " + NEWS_ONLY + " AND " +
           "(:keyword IS NULL OR n.title LIKE %:keyword% OR n.summary LIKE %:keyword%) AND " +
           "(:category IS NULL OR n.category = :category) AND " +
           "(:status IS NULL OR CAST(n.status AS string) = :status)")
    Page<News> adminSearch(@Param("keyword") String keyword,
                           @Param("policyTitles") java.util.List<String> policyTitles,
                           @Param("category") String category,
                           @Param("status") String status,
                           Pageable pageable);
}
