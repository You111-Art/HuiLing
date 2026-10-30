package com.feibaodian.backend.entity;

import com.feibaodian.backend.entity.StringListConverter;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 特产信息实体类
 */
@Data
@ToString
@Entity
@Table(name = "specialties")
public class Specialty {
    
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
    
    @Column(name = "origin", length = 100)
    private String origin;
    
    @Column(name = "category", length = 50)
    private String category;
    
    @Column(name = "price", length = 100)
    private String price;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "features", columnDefinition = "JSON")
    private List<String> features;
    
    @Column(name = "season", length = 100)
    private String season;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "certification", columnDefinition = "JSON")
    private List<String> certification;
    
    @Column(name = "nutritional_value", columnDefinition = "TEXT")
    private String nutritionalValue;
    
    @Column(name = "storage_method", columnDefinition = "TEXT")
    private String storageMethod;
    
    @Column(name = "production_process", columnDefinition = "TEXT")
    private String productionProcess;
    
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;
    
    @Convert(converter = StringListConverter.class)
    @Column(name = "purchase_channels", columnDefinition = "JSON")
    private List<String> purchaseChannels;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SpecialtyStatus status = SpecialtyStatus.ACTIVE;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Column(name = "view_count")
    private Long viewCount = 0L;
    
    @Column(name = "sales_count")
    private Long salesCount = 0L;
    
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
     * 特产状态枚举
     */
    public enum SpecialtyStatus {
        ACTIVE("上架"),
        INACTIVE("下架"),
        OUT_OF_STOCK("缺货");
        
        private final String description;
        
        SpecialtyStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
