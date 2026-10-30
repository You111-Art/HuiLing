package com.feibaodian.backend.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "user_feedback")
public class UserFeedback {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type", nullable = false)
    private FeedbackType feedbackType = FeedbackType.SUGGESTION;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "contact_info", length = 100)
    private String contactInfo;
    
    @ElementCollection
    @CollectionTable(name = "feedback_images", joinColumns = @JoinColumn(name = "feedback_id"))
    @Column(name = "image_url")
    private List<String> images;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeedbackStatus status = FeedbackStatus.PENDING;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;
    
    @Column(name = "admin_reply", columnDefinition = "TEXT")
    private String adminReply;
    
    @Column(name = "admin_id")
    private Long adminId;
    
    @Column(name = "processed_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime processedAt;
    
    @Column(name = "resolved_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime resolvedAt;
    
    @Column
    private Integer rating; // 1-5分
    
    @Column(length = 200)
    private String tags;
    
    @Column(length = 50)
    private String source = "miniprogram";
    
    @Column(name = "device_info", length = 500)
    private String deviceInfo;
    
    @Column(length = 50)
    private String version;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // 反馈类型枚举
    public enum FeedbackType {
        SUGGESTION("功能建议"),
        BUG("问题反馈"), 
        COMPLAINT("服务投诉"),
        OTHER("其他");
        
        private final String description;
        
        FeedbackType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 处理状态枚举
    public enum FeedbackStatus {
        PENDING("待处理"),
        PROCESSING("处理中"),
        RESOLVED("已解决"),
        CLOSED("已关闭");
        
        private final String description;
        
        FeedbackStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 优先级枚举
    public enum Priority {
        LOW("低"),
        MEDIUM("中"),
        HIGH("高"),
        URGENT("紧急");
        
        private final String description;
        
        Priority(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 便捷方法：获取反馈类型描述
    public String getFeedbackTypeDescription() {
        return feedbackType != null ? feedbackType.getDescription() : "";
    }
    
    // 便捷方法：获取状态描述
    public String getStatusDescription() {
        return status != null ? status.getDescription() : "";
    }
    
    // 便捷方法：获取优先级描述
    public String getPriorityDescription() {
        return priority != null ? priority.getDescription() : "";
    }
    
    // 便捷方法：判断是否已处理
    public boolean isProcessed() {
        return status == FeedbackStatus.PROCESSING || 
               status == FeedbackStatus.RESOLVED || 
               status == FeedbackStatus.CLOSED;
    }
    
    // 便捷方法：判断是否已解决
    public boolean isResolved() {
        return status == FeedbackStatus.RESOLVED || status == FeedbackStatus.CLOSED;
    }
}
