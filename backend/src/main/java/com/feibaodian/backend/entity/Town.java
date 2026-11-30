package com.feibaodian.backend.entity;

import com.feibaodian.backend.entity.StringListConverter;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 乡镇信息实体类
 */
@Data
@ToString
@Entity
@Table(name = "towns")
public class Town {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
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
    
    @Column(name = "area", precision = 10, scale = 2)
    private BigDecimal area;
    
    @Column(name = "population", precision = 8, scale = 2)
    private BigDecimal population;
    
    @Column(name = "industry", length = 100)
    private String industry;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "features", columnDefinition = "JSON")
    private List<String> features;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "attractions", columnDefinition = "JSON")
    private List<String> attractions;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "specialties", columnDefinition = "JSON")
    private List<String> specialties;
    
    @Column(name = "location", length = 200)
    private String location;
    
    @Column(name = "coordinates", length = 100)
    private String coordinates;
    
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;
    
    @Column(name = "contact_address", length = 300)
    private String contactAddress;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TownStatus status = TownStatus.ACTIVE;
    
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
     * 乡镇状态枚举
     */
    public enum TownStatus {
        ACTIVE("正常"),
        INACTIVE("停用");
        
        private final String description;
        
        TownStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
