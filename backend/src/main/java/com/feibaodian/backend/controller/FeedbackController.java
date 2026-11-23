package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.UserFeedback;
import com.feibaodian.backend.service.FeedbackImageService;
import com.feibaodian.backend.service.UserFeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class FeedbackController {
    
    private final UserFeedbackService feedbackService;
    private final FeedbackImageService feedbackImageService;

    /** 小程序截图上传，沿用反馈接口的 JWT 登录校验。 */
    @PostMapping("/images")
    public ApiResponse<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            return ApiResponse.success("截图上传成功", feedbackImageService.upload(file));
        } catch (IllegalArgumentException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("反馈截图上传失败", e);
            return ApiResponse.error("截图上传失败，请稍后重试");
        }
    }
    
    /**
     * 提交用户反馈
     */
    @PostMapping
    public ApiResponse<UserFeedback> submitFeedback(@RequestBody UserFeedback feedback, 
                                                   HttpServletRequest request) {
        try {
            feedbackImageService.validateImages(feedback.getImages());
            log.info("收到用户反馈提交请求: type={}, content length={}", 
                    feedback.getFeedbackType(), 
                    feedback.getContent() != null ? feedback.getContent().length() : 0);
            
            // 从请求头获取用户ID（实际项目中应该从JWT token中解析）
            String userIdHeader = request.getHeader("User-Id");
            if (userIdHeader != null) {
                feedback.setUserId(Long.parseLong(userIdHeader));
            }
            
            // 设置设备信息，确保不超过字段长度限制（临时限制为200直到数据库迁移完成）
            String deviceInfo = feedback.getDeviceInfo();
            if (deviceInfo != null && deviceInfo.length() > 200) {
                deviceInfo = deviceInfo.substring(0, 197) + "...";
                feedback.setDeviceInfo(deviceInfo);
            }
            
            String userAgent = request.getHeader("User-Agent");
            if (userAgent != null && userAgent.length() > 200) {
                userAgent = userAgent.substring(0, 197) + "...";
            }
            // 如果前端没有提供设备信息，使用User-Agent
            if (feedback.getDeviceInfo() == null) {
                feedback.setDeviceInfo(userAgent);
            }
            
            // 设置来源
            if (feedback.getSource() == null) {
                feedback.setSource("miniprogram");
            }
            
            UserFeedback createdFeedback = feedbackService.createFeedback(feedback);
            
            log.info("用户反馈提交成功: feedbackId={}, userId={}", 
                    createdFeedback.getId(), createdFeedback.getUserId());
            
            return ApiResponse.success("反馈提交成功", createdFeedback);
        } catch (Exception e) {
            log.error("提交用户反馈失败: {}", e.getMessage(), e);
            return ApiResponse.error("提交反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户的反馈列表
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<Page<UserFeedback>> getUserFeedbacks(@PathVariable Long userId,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size,
                                                           @RequestParam(defaultValue = "createdAt") String sortBy,
                                                           @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<UserFeedback> feedbacks = feedbackService.getUserFeedbacks(userId, pageable);
            
            log.debug("获取用户反馈列表成功: userId={}, total={}", userId, feedbacks.getTotalElements());
            return ApiResponse.success(feedbacks);
        } catch (Exception e) {
            log.error("获取用户反馈列表失败: userId={}, error={}", userId, e.getMessage(), e);
            return ApiResponse.error("获取反馈列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取反馈详情
     */
    @GetMapping("/{id}")
    public ApiResponse<UserFeedback> getFeedbackById(@PathVariable Long id) {
        try {
            UserFeedback feedback = feedbackService.getFeedbackById(id)
                    .orElseThrow(() -> new RuntimeException("反馈不存在"));
            
            log.debug("获取反馈详情成功: feedbackId={}", id);
            return ApiResponse.success(feedback);
        } catch (Exception e) {
            log.error("获取反馈详情失败: feedbackId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error("获取反馈详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 管理员获取所有反馈列表
     */
    @GetMapping("/admin/all")
    public ApiResponse<Page<UserFeedback>> getAllFeedbacks(@RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size,
                                                          @RequestParam(defaultValue = "createdAt") String sortBy,
                                                          @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<UserFeedback> feedbacks = feedbackService.getAllFeedbacks(pageable);
            
            log.debug("管理员获取所有反馈列表成功: total={}", feedbacks.getTotalElements());
            return ApiResponse.success(feedbacks);
        } catch (Exception e) {
            log.error("管理员获取反馈列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取反馈列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 多条件搜索反馈
     */
    @GetMapping("/search")
    public ApiResponse<Page<UserFeedback>> searchFeedbacks(@RequestParam(required = false) Long userId,
                                                          @RequestParam(required = false) UserFeedback.FeedbackType feedbackType,
                                                          @RequestParam(required = false) UserFeedback.FeedbackStatus status,
                                                          @RequestParam(required = false) UserFeedback.Priority priority,
                                                          @RequestParam(required = false) String keyword,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            
            Page<UserFeedback> feedbacks = feedbackService.searchFeedbacks(
                    userId, feedbackType, status, priority, keyword, pageable);
            
            log.debug("搜索反馈成功: keyword={}, total={}", keyword, feedbacks.getTotalElements());
            return ApiResponse.success(feedbacks);
        } catch (Exception e) {
            log.error("搜索反馈失败: keyword={}, error={}", keyword, e.getMessage(), e);
            return ApiResponse.error("搜索反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取待处理的反馈
     */
    @GetMapping("/admin/pending")
    public ApiResponse<Page<UserFeedback>> getPendingFeedbacks(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<UserFeedback> feedbacks = feedbackService.getPendingFeedbacks(pageable);
            
            log.debug("获取待处理反馈成功: total={}", feedbacks.getTotalElements());
            return ApiResponse.success(feedbacks);
        } catch (Exception e) {
            log.error("获取待处理反馈失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取待处理反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取高优先级待处理反馈
     */
    @GetMapping("/admin/high-priority")
    public ApiResponse<List<UserFeedback>> getHighPriorityFeedbacks() {
        try {
            List<UserFeedback> feedbacks = feedbackService.getHighPriorityPendingFeedbacks();
            
            log.debug("获取高优先级反馈成功: count={}", feedbacks.size());
            return ApiResponse.success(feedbacks);
        } catch (Exception e) {
            log.error("获取高优先级反馈失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取高优先级反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 管理员处理反馈
     */
    @PostMapping("/{id}/process")
    public ApiResponse<UserFeedback> processFeedback(@PathVariable Long id,
                                                    @RequestParam String adminReply,
                                                    HttpServletRequest request) {
        try {
            // 从请求头获取管理员ID（实际项目中应该从JWT token中解析）
            String adminIdHeader = request.getHeader("Admin-Id");
            Long adminId = adminIdHeader != null ? Long.parseLong(adminIdHeader) : 1L;
            
            UserFeedback processedFeedback = feedbackService.processFeedback(id, adminReply, adminId);
            
            log.info("反馈处理成功: feedbackId={}, adminId={}", id, adminId);
            return ApiResponse.success("反馈处理成功", processedFeedback);
        } catch (Exception e) {
            log.error("处理反馈失败: feedbackId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error("处理反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 管理员解决反馈
     */
    @PostMapping("/{id}/resolve")
    public ApiResponse<UserFeedback> resolveFeedback(@PathVariable Long id,
                                                    @RequestParam(required = false) String finalReply,
                                                    HttpServletRequest request) {
        try {
            // 从请求头获取管理员ID
            String adminIdHeader = request.getHeader("Admin-Id");
            Long adminId = adminIdHeader != null ? Long.parseLong(adminIdHeader) : 1L;
            
            UserFeedback resolvedFeedback = feedbackService.resolveFeedback(id, finalReply, adminId);
            
            log.info("反馈解决成功: feedbackId={}, adminId={}", id, adminId);
            return ApiResponse.success("反馈解决成功", resolvedFeedback);
        } catch (Exception e) {
            log.error("解决反馈失败: feedbackId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error("解决反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 管理员关闭反馈
     */
    @PostMapping("/{id}/close")
    public ApiResponse<UserFeedback> closeFeedback(@PathVariable Long id,
                                                  @RequestParam(required = false) String reason,
                                                  HttpServletRequest request) {
        try {
            // 从请求头获取管理员ID
            String adminIdHeader = request.getHeader("Admin-Id");
            Long adminId = adminIdHeader != null ? Long.parseLong(adminIdHeader) : 1L;
            
            UserFeedback closedFeedback = feedbackService.closeFeedback(id, reason, adminId);
            
            log.info("反馈关闭成功: feedbackId={}, adminId={}", id, adminId);
            return ApiResponse.success("反馈关闭成功", closedFeedback);
        } catch (Exception e) {
            log.error("关闭反馈失败: feedbackId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error("关闭反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 用户评价反馈处理结果
     */
    @PostMapping("/{id}/rate")
    public ApiResponse<UserFeedback> rateFeedback(@PathVariable Long id,
                                                 @RequestParam Integer rating,
                                                 HttpServletRequest request) {
        try {
            // 从请求头获取用户ID
            String userIdHeader = request.getHeader("User-Id");
            Long userId = userIdHeader != null ? Long.parseLong(userIdHeader) : null;
            
            if (userId == null) {
                return ApiResponse.error("用户身份验证失败");
            }
            
            UserFeedback ratedFeedback = feedbackService.rateFeedback(id, rating, userId);
            
            log.info("反馈评价成功: feedbackId={}, rating={}, userId={}", id, rating, userId);
            return ApiResponse.success("评价成功", ratedFeedback);
        } catch (Exception e) {
            log.error("评价反馈失败: feedbackId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error("评价反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新反馈优先级
     */
    @PutMapping("/{id}/priority")
    public ApiResponse<UserFeedback> updatePriority(@PathVariable Long id,
                                                   @RequestParam UserFeedback.Priority priority,
                                                   HttpServletRequest request) {
        try {
            // 从请求头获取管理员ID
            String adminIdHeader = request.getHeader("Admin-Id");
            Long adminId = adminIdHeader != null ? Long.parseLong(adminIdHeader) : 1L;
            
            UserFeedback updatedFeedback = feedbackService.updatePriority(id, priority, adminId);
            
            log.info("反馈优先级更新成功: feedbackId={}, priority={}, adminId={}", id, priority, adminId);
            return ApiResponse.success("优先级更新成功", updatedFeedback);
        } catch (Exception e) {
            log.error("更新反馈优先级失败: feedbackId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error("更新优先级失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除反馈
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteFeedback(@PathVariable Long id) {
        try {
            feedbackService.deleteFeedback(id);
            
            log.info("反馈删除成功: feedbackId={}", id);
            return ApiResponse.success("反馈删除成功", null);
        } catch (Exception e) {
            log.error("删除反馈失败: feedbackId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error("删除反馈失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取反馈统计信息
     */
    @GetMapping("/admin/statistics")
    public ApiResponse<Map<String, Object>> getFeedbackStatistics() {
        try {
            Map<String, Object> statistics = feedbackService.getFeedbackStatistics();
            
            log.debug("获取反馈统计信息成功");
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取反馈统计信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取超时未处理的反馈
     */
    @GetMapping("/admin/overdue")
    public ApiResponse<List<UserFeedback>> getOverdueFeedbacks(@RequestParam(defaultValue = "24") int timeoutHours) {
        try {
            List<UserFeedback> overdueFeedbacks = feedbackService.getOverdueFeedbacks(timeoutHours);
            
            log.debug("获取超时反馈成功: count={}, timeoutHours={}", overdueFeedbacks.size(), timeoutHours);
            return ApiResponse.success(overdueFeedbacks);
        } catch (Exception e) {
            log.error("获取超时反馈失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取超时反馈失败: " + e.getMessage());
        }
    }
}
