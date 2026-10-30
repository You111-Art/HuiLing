package com.feibaodian.backend.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "housekeeping_service_areas")
@EqualsAndHashCode(callSuper = false)
public class HousekeepingServiceArea {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "company_id", nullable = false)
    private Long companyId;
    
    @Column(name = "area_name", nullable = false, length = 100)
    private String areaName;
    
    @Column(name = "area_code", length = 20)
    private String areaCode;
    
    @Column(name = "extra_fee", precision = 8, scale = 2)
    private BigDecimal extraFee = BigDecimal.ZERO;
    
    @Column(name = "min_order_amount", precision = 10, scale = 2)
    private BigDecimal minOrderAmount = BigDecimal.ZERO;
    
    @Column(name = "delivery_time")
    private Integer deliveryTime = 60;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AreaStatus status = AreaStatus.ACTIVE;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // 关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", insertable = false, updatable = false)
    private HousekeepingCompany company;
    
    public enum AreaStatus {
        ACTIVE,
        INACTIVE
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
