package com.feibaodian.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "insurance_products")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class InsuranceProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(unique = true, length = 50)
    private String code;

    @Column(name = "short_desc", length = 200)
    private String shortDesc;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String image;

    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> images;

    @Enumerated(EnumType.STRING)
    private Category category = Category.CROP;

    @Column(length = 100)
    private String insurer;

    @Convert(converter = StringListConverter.class)
    @Column(name = "coverage_items", columnDefinition = "TEXT")
    private List<String> coverageItems;

    @Column(name = "coverage_amount_min")
    private Double coverageAmountMin;

    @Column(name = "coverage_amount_max")
    private Double coverageAmountMax;

    @Column(name = "premium_rate")
    private Double premiumRate; // 百分比

    @Enumerated(EnumType.STRING)
    @Column(name = "premium_calc_method")
    private PremiumCalcMethod premiumCalcMethod = PremiumCalcMethod.PERCENTAGE;

    @Column(length = 20)
    private String unit; // 计量单位（亩/头/台）

    @Column(name = "term_months")
    private Integer termMonths = 12;

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.ACTIVE;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Category {
        CROP, LIVESTOCK, EQUIPMENT, COMPREHENSIVE
    }

    public enum PremiumCalcMethod {
        FIXED, PER_AREA, PER_HEAD, PERCENTAGE
    }

    public enum ProductStatus {
        ACTIVE, INACTIVE
    }
}