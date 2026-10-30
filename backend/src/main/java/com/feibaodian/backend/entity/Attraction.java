package com.feibaodian.backend.entity;

import com.feibaodian.backend.entity.StringListConverter;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 景点信息实体类
 */
@Data
@ToString
@Entity
@Table(name = "attractions")
public class Attraction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "town_id", nullable = false)
    private Long townId;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "short_desc", length = 200)
    private String shortDesc;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "image", length = 500)
    private String image;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "images", columnDefinition = "JSON")
    private List<String> images;
    
    @Column(name = "location", length = 200)
    private String location;
    
    @Column(name = "coordinates", length = 100)
    private String coordinates;
    
    @Column(name = "type", length = 50)
    private String type;
    
    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;
    
    @Column(name = "open_time", length = 100)
    private String openTime;
    
    @Column(name = "ticket", length = 100)
    private String ticket;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "features", columnDefinition = "JSON")
    private List<String> features;
    
    @Column(name = "best_season", length = 100)
    private String bestSeason;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "facilities", columnDefinition = "JSON")
    private List<String> facilities;
    
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;
    
    @Column(name = "website", length = 300)
    private String website;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AttractionStatus status = AttractionStatus.ACTIVE;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Column(name = "view_count")
    private Long viewCount = 0L;
    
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
     * 景点状态枚举
     */
    public enum AttractionStatus {
        ACTIVE("正常"),
        INACTIVE("停用"),
        MAINTENANCE("维护中");
        
        private final String description;
        
        AttractionStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
