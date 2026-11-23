package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.UserFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserFeedbackRepository extends JpaRepository<UserFeedback, Long> {

    List<UserFeedback.FeedbackStatus> OPEN_STATUSES = List.of(
            UserFeedback.FeedbackStatus.PENDING, UserFeedback.FeedbackStatus.PROCESSING);
    
    /**
     * 根据用户ID查找反馈
     */
    Page<UserFeedback> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    /**
     * 根据反馈类型查找
     */
    Page<UserFeedback> findByFeedbackTypeOrderByCreatedAtDesc(UserFeedback.FeedbackType feedbackType, Pageable pageable);
    
    /**
     * 根据处理状态查找
     */
    Page<UserFeedback> findByStatusOrderByCreatedAtDesc(UserFeedback.FeedbackStatus status, Pageable pageable);
    
    /**
     * 根据优先级查找
     */
    Page<UserFeedback> findByPriorityOrderByCreatedAtDesc(UserFeedback.Priority priority, Pageable pageable);
    
    /**
     * 查找待处理的反馈
     */
    Page<UserFeedback> findByStatusInOrderByPriorityDescCreatedAtAsc(
            List<UserFeedback.FeedbackStatus> statuses, Pageable pageable);
    
    /**
     * 统计各状态的反馈数量
     */
    @Query("SELECT f.status, COUNT(f) FROM UserFeedback f GROUP BY f.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计各类型的反馈数量
     */
    @Query("SELECT f.feedbackType, COUNT(f) FROM UserFeedback f GROUP BY f.feedbackType")
    List<Object[]> countByFeedbackType();
    
    /**
     * 统计用户的反馈数量
     */
    long countByUserId(Long userId);
    
    /**
     * 查找指定时间范围内的反馈
     */
    Page<UserFeedback> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 根据关键词搜索反馈内容
     */
    @Query("SELECT f FROM UserFeedback f WHERE f.content LIKE %:keyword% " +
           "OR f.adminReply LIKE %:keyword% ORDER BY f.createdAt DESC")
    Page<UserFeedback> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 多条件查询反馈
     */
    @Query("SELECT f FROM UserFeedback f WHERE " +
           "(:userId IS NULL OR f.userId = :userId) AND " +
           "(:feedbackType IS NULL OR f.feedbackType = :feedbackType) AND " +
           "(:status IS NULL OR f.status = :status) AND " +
           "(:priority IS NULL OR f.priority = :priority) AND " +
           "(:keyword IS NULL OR f.content LIKE %:keyword% OR f.adminReply LIKE %:keyword%) " +
           "ORDER BY f.priority DESC, f.createdAt DESC")
    Page<UserFeedback> findByMultipleConditions(
            @Param("userId") Long userId,
            @Param("feedbackType") UserFeedback.FeedbackType feedbackType,
            @Param("status") UserFeedback.FeedbackStatus status,
            @Param("priority") UserFeedback.Priority priority,
            @Param("keyword") String keyword,
            Pageable pageable);
    
    /**
     * 查找高优先级待处理反馈
     */
    @Query("SELECT f FROM UserFeedback f WHERE f.status IN ('PENDING', 'PROCESSING') " +
           "AND f.priority IN ('HIGH', 'URGENT') ORDER BY f.priority DESC, f.createdAt ASC")
    List<UserFeedback> findHighPriorityPendingFeedback();
    
    /**
     * 统计指定时间段内的反馈数量
     */
    @Query("SELECT COUNT(f) FROM UserFeedback f WHERE f.createdAt >= :startTime AND f.createdAt <= :endTime")
    long countByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找超时未处理的反馈（创建超过指定小时数且仍为待处理状态）
     */
    @Query("SELECT f FROM UserFeedback f WHERE f.status = 'PENDING' " +
           "AND f.createdAt < :timeThreshold ORDER BY f.createdAt ASC")
    List<UserFeedback> findOverduePendingFeedback(@Param("timeThreshold") LocalDateTime timeThreshold);
    
    /**
     * 根据管理员ID查找处理的反馈
     */
    Page<UserFeedback> findByAdminIdOrderByProcessedAtDesc(Long adminId, Pageable pageable);
    
    /**
     * 查找有评分的反馈
     */
    Page<UserFeedback> findByRatingIsNotNullOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * 计算平均满意度评分
     */
    @Query("SELECT AVG(f.rating) FROM UserFeedback f WHERE f.rating IS NOT NULL")
    Double calculateAverageRating();
}
