package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 诈骗分类实体
 */
@Data
@Entity
@Table(name = "fraud_categories")
public class FraudCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 200)
    private String description;

    /** 风险等级：critical / high / medium / low */
    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    /** 案例数量（冗余统计字段） */
    @Column(name = "case_count")
    private Integer caseCount = 0;

    /** 关键词列表（JSON存储） */
    @ElementCollection
    @CollectionTable(name = "fraud_category_keywords", joinColumns = @JoinColumn(name = "category_id"))
    @Column(name = "keyword")
    private List<String> keywords;

    /** 排序权重，越大越靠前 */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
