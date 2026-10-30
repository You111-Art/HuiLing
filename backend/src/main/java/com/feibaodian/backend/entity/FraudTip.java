package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 防骗技巧实体
 */
@Data
@Entity
@Table(name = "fraud_tips")
public class FraudTip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 50)
    private String category;

    @Column(length = 500)
    private String description;

    /** emoji图标 */
    @Column(length = 20)
    private String icon;

    /** 风险等级：critical / high / medium / low */
    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    /** 详细说明列表（JSON存储） */
    @ElementCollection
    @CollectionTable(name = "fraud_tip_details", joinColumns = @JoinColumn(name = "tip_id"))
    @Column(name = "detail", length = 500)
    private List<String> details;

    /** 常见案例列表（JSON存储） */
    @ElementCollection
    @CollectionTable(name = "fraud_tip_examples", joinColumns = @JoinColumn(name = "tip_id"))
    @Column(name = "example", length = 500)
    private List<String> examples;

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
