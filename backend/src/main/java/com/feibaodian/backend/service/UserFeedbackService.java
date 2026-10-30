package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.UserFeedback;
import com.feibaodian.backend.repository.UserFeedbackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFeedbackService {
    
    private final UserFeedbackRepository feedbackRepository;
    
    /**
     * 创建用户反馈
     */
    @Transactional
    public UserFeedback createFeedback(UserFeedback feedback) {
        log.info("创建用户反馈: userId={}, type={}, content length={}", 
                feedback.getUserId(), feedback.getFeedbackType(), 
                feedback.getContent() != null ? feedback.getContent().length() : 0);
        
        // 设置默认值
        if (feedback.getStatus() == null) {
            feedback.setStatus(UserFeedback.FeedbackStatus.PENDING);
        }
        if (feedback.getPriority() == null) {
            feedback.setPriority(determinePriority(feedback));
        }
        if (!StringUtils.hasText(feedback.getSource())) {
            feedback.setSource("miniprogram");
        }
        
        UserFeedback savedFeedback = feedbackRepository.save(feedback);
        log.info("用户反馈创建成功: id={}", savedFeedback.getId());
        
        return savedFeedback;
    }
    
    /**
     * 根据ID获取反馈详情
     */
    public Optional<UserFeedback> getFeedbackById(Long id) {
        log.debug("获取反馈详情: id={}", id);
        return feedbackRepository.findById(id);
    }
    
    /**
     * 获取用户的反馈列表
     */
    public Page<UserFeedback> getUserFeedbacks(Long userId, Pageable pageable) {
        log.debug("获取用户反馈列表: userId={}, page={}, size={}", 
                userId, pageable.getPageNumber(), pageable.getPageSize());
        return feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    /**
     * 获取所有反馈列表（管理员使用）
     */
    public Page<UserFeedback> getAllFeedbacks(Pageable pageable) {
        log.debug("获取所有反馈列表: page={}, size={}", 
                pageable.getPageNumber(), pageable.getPageSize());
        return feedbackRepository.findAll(pageable);
    }
    
    /**
     * 多条件查询反馈
     */
    public Page<UserFeedback> searchFeedbacks(Long userId, 
                                            UserFeedback.FeedbackType feedbackType,
                                            UserFeedback.FeedbackStatus status,
                                            UserFeedback.Priority priority,
                                            String keyword,
                                            Pageable pageable) {
        log.debug("多条件查询反馈: userId={}, type={}, status={}, priority={}, keyword={}", 
                userId, feedbackType, status, priority, keyword);
        
        return feedbackRepository.findByMultipleConditions(
                userId, feedbackType, status, priority, keyword, pageable);
    }
    
    /**
     * 根据状态获取反馈列表
     */
    public Page<UserFeedback> getFeedbacksByStatus(UserFeedback.FeedbackStatus status, Pageable pageable) {
        log.debug("根据状态获取反馈: status={}", status);
        return feedbackRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }
    
    /**
     * 获取待处理的反馈
     */
    public Page<UserFeedback> getPendingFeedbacks(Pageable pageable) {
        List<UserFeedback.FeedbackStatus> pendingStatuses = Arrays.asList(
                UserFeedback.FeedbackStatus.PENDING, 
                UserFeedback.FeedbackStatus.PROCESSING
        );
        return feedbackRepository.findByStatusInOrderByPriorityDescCreatedAtAsc(pendingStatuses, pageable);
    }
    
    /**
     * 获取高优先级待处理反馈
     */
    public List<UserFeedback> getHighPriorityPendingFeedbacks() {
        return feedbackRepository.findHighPriorityPendingFeedback();
    }
    
    /**
     * 处理反馈（管理员回复）
     */
    @Transactional
    public UserFeedback processFeedback(Long feedbackId, String adminReply, Long adminId) {
        log.info("处理反馈: feedbackId={}, adminId={}", feedbackId, adminId);
        
        UserFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("反馈不存在: " + feedbackId));
        
        feedback.setAdminReply(adminReply);
        feedback.setAdminId(adminId);
        feedback.setStatus(UserFeedback.FeedbackStatus.PROCESSING);
        feedback.setProcessedAt(LocalDateTime.now());
        
        UserFeedback updatedFeedback = feedbackRepository.save(feedback);
        log.info("反馈处理成功: feedbackId={}", feedbackId);
        
        return updatedFeedback;
    }
    
    /**
     * 解决反馈
     */
    @Transactional
    public UserFeedback resolveFeedback(Long feedbackId, String finalReply, Long adminId) {
        log.info("解决反馈: feedbackId={}, adminId={}", feedbackId, adminId);
        
        UserFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("反馈不存在: " + feedbackId));
        
        if (StringUtils.hasText(finalReply)) {
            feedback.setAdminReply(finalReply);
        }
        feedback.setAdminId(adminId);
        feedback.setStatus(UserFeedback.FeedbackStatus.RESOLVED);
        feedback.setResolvedAt(LocalDateTime.now());
        
        if (feedback.getProcessedAt() == null) {
            feedback.setProcessedAt(LocalDateTime.now());
        }
        
        UserFeedback resolvedFeedback = feedbackRepository.save(feedback);
        log.info("反馈解决成功: feedbackId={}", feedbackId);
        
        return resolvedFeedback;
    }
    
    /**
     * 关闭反馈
     */
    @Transactional
    public UserFeedback closeFeedback(Long feedbackId, String reason, Long adminId) {
        log.info("关闭反馈: feedbackId={}, adminId={}", feedbackId, adminId);
        
        UserFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("反馈不存在: " + feedbackId));
        
        if (StringUtils.hasText(reason)) {
            String currentReply = feedback.getAdminReply();
            String closureNote = "[反馈已关闭] " + reason;
            feedback.setAdminReply(StringUtils.hasText(currentReply) ? 
                    currentReply + "\n\n" + closureNote : closureNote);
        }
        
        feedback.setAdminId(adminId);
        feedback.setStatus(UserFeedback.FeedbackStatus.CLOSED);
        feedback.setResolvedAt(LocalDateTime.now());
        
        if (feedback.getProcessedAt() == null) {
            feedback.setProcessedAt(LocalDateTime.now());
        }
        
        UserFeedback closedFeedback = feedbackRepository.save(feedback);
        log.info("反馈关闭成功: feedbackId={}", feedbackId);
        
        return closedFeedback;
    }
    
    /**
     * 用户评价反馈处理结果
     */
    @Transactional
    public UserFeedback rateFeedback(Long feedbackId, Integer rating, Long userId) {
        log.info("用户评价反馈: feedbackId={}, rating={}, userId={}", feedbackId, rating, userId);
        
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("评分必须在1-5之间");
        }
        
        UserFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("反馈不存在: " + feedbackId));
        
        // 验证是否为反馈创建者
        if (!Objects.equals(feedback.getUserId(), userId)) {
            throw new RuntimeException("只能对自己的反馈进行评价");
        }
        
        // 只能对已解决的反馈进行评价
        if (feedback.getStatus() != UserFeedback.FeedbackStatus.RESOLVED) {
            throw new RuntimeException("只能对已解决的反馈进行评价");
        }
        
        feedback.setRating(rating);
        UserFeedback ratedFeedback = feedbackRepository.save(feedback);
        log.info("反馈评价成功: feedbackId={}, rating={}", feedbackId, rating);
        
        return ratedFeedback;
    }
    
    /**
     * 更新反馈优先级
     */
    @Transactional
    public UserFeedback updatePriority(Long feedbackId, UserFeedback.Priority priority, Long adminId) {
        log.info("更新反馈优先级: feedbackId={}, priority={}, adminId={}", feedbackId, priority, adminId);
        
        UserFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("反馈不存在: " + feedbackId));
        
        feedback.setPriority(priority);
        UserFeedback updatedFeedback = feedbackRepository.save(feedback);
        log.info("反馈优先级更新成功: feedbackId={}", feedbackId);
        
        return updatedFeedback;
    }
    
    /**
     * 删除反馈
     */
    @Transactional
    public void deleteFeedback(Long feedbackId) {
        log.info("删除反馈: feedbackId={}", feedbackId);
        
        if (!feedbackRepository.existsById(feedbackId)) {
            throw new RuntimeException("反馈不存在: " + feedbackId);
        }
        
        feedbackRepository.deleteById(feedbackId);
        log.info("反馈删除成功: feedbackId={}", feedbackId);
    }
    
    /**
     * 获取反馈统计信息
     */
    public Map<String, Object> getFeedbackStatistics() {
        log.debug("获取反馈统计信息");
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 按状态统计
        List<Object[]> statusCounts = feedbackRepository.countByStatus();
        Map<String, Long> statusStats = new HashMap<>();
        for (Object[] row : statusCounts) {
            UserFeedback.FeedbackStatus status = (UserFeedback.FeedbackStatus) row[0];
            Long count = (Long) row[1];
            statusStats.put(status.name(), count);
        }
        statistics.put("statusStats", statusStats);
        
        // 按类型统计
        List<Object[]> typeCounts = feedbackRepository.countByFeedbackType();
        Map<String, Long> typeStats = new HashMap<>();
        for (Object[] row : typeCounts) {
            UserFeedback.FeedbackType type = (UserFeedback.FeedbackType) row[0];
            Long count = (Long) row[1];
            typeStats.put(type.name(), count);
        }
        statistics.put("typeStats", typeStats);
        
        // 总数统计
        long totalCount = feedbackRepository.count();
        statistics.put("totalCount", totalCount);
        
        // 平均评分
        Double averageRating = feedbackRepository.calculateAverageRating();
        statistics.put("averageRating", averageRating != null ? averageRating : 0.0);
        
        // 今日新增
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime todayEnd = todayStart.plusDays(1);
        long todayCount = feedbackRepository.countByTimeRange(todayStart, todayEnd);
        statistics.put("todayCount", todayCount);
        
        log.debug("反馈统计信息获取完成: totalCount={}, todayCount={}, averageRating={}", 
                totalCount, todayCount, averageRating);
        
        return statistics;
    }
    
    /**
     * 获取超时未处理的反馈
     */
    public List<UserFeedback> getOverdueFeedbacks(int timeoutHours) {
        LocalDateTime threshold = LocalDateTime.now().minusHours(timeoutHours);
        return feedbackRepository.findOverduePendingFeedback(threshold);
    }
    
    /**
     * 根据内容和类型自动确定优先级
     */
    private UserFeedback.Priority determinePriority(UserFeedback feedback) {
        String content = feedback.getContent().toLowerCase();
        UserFeedback.FeedbackType type = feedback.getFeedbackType();
        
        // 根据关键词判断优先级
        if (content.contains("无法使用") || content.contains("系统崩溃") || 
            content.contains("数据丢失") || content.contains("严重") ||
            content.contains("紧急") || content.contains("立即")) {
            return UserFeedback.Priority.URGENT;
        }
        
        if (content.contains("bug") || content.contains("错误") || 
            content.contains("问题") || type == UserFeedback.FeedbackType.BUG ||
            type == UserFeedback.FeedbackType.COMPLAINT) {
            return UserFeedback.Priority.HIGH;
        }
        
        if (type == UserFeedback.FeedbackType.SUGGESTION) {
            return UserFeedback.Priority.LOW;
        }
        
        return UserFeedback.Priority.MEDIUM;
    }
}
