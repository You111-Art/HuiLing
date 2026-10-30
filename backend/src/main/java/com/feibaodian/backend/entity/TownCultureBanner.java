package com.feibaodian.backend.entity;

import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 乡镇风采轮播图实体类
 */
@Data
@ToString
@Entity
@Table(name = "town_culture_banners")
public class TownCultureBanner {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "title", nullable = false, length = 100)
    private String title;
    
    @Column(name = "subtitle", length = 200)
    private String subtitle;
    
    @Column(name = "image", nullable = false, length = 500)
    private String image;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "link_type", nullable = false)
    private LinkType linkType = LinkType.NONE;
    
    @Column(name = "target_id")
    private Long targetId;
    
    @Column(name = "external_url", length = 500)
    private String externalUrl;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "background_color", length = 20)
    private String backgroundColor;
    
    @Column(name = "text_color", length = 20)
    private String textColor;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "position")
    private Position position = Position.CENTER;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BannerStatus status = BannerStatus.ACTIVE;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "click_count")
    private Long clickCount = 0L;
    
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * 链接类型枚举
     */
    public enum LinkType {
        TOWN("乡镇"),
        ATTRACTION("景点"),
        SPECIALTY("特产"),
        EXTERNAL("外部链接"),
        NONE("无链接");
        
        private final String description;
        
        LinkType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 文字位置枚举
     */
    public enum Position {
        LEFT("左对齐"),
        CENTER("居中"),
        RIGHT("右对齐");
        
        private final String description;
        
        Position(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 轮播图状态枚举
     */
    public enum BannerStatus {
        ACTIVE("启用"),
        INACTIVE("停用");
        
        private final String description;
        
        BannerStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
