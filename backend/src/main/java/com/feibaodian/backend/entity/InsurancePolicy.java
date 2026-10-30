package com.feibaodian.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "insurance_policies")
public class InsurancePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private InsuranceProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @Column(name = "policy_number", unique = true, nullable = false, length = 50)
    private String policyNumber;

    @Column(name = "insured_name", nullable = false, length = 100)
    private String insuredName;

    @Column(name = "id_card", length = 20)
    private String idCard;

    @Column(length = 20)
    private String phone;

    @Column(length = 200)
    private String address;

    @Column(name = "farm_type", length = 50)
    private String farmType;

    @Column(name = "area_size")
    private Double areaSize;

    @Column(name = "livestock_count")
    private Integer livestockCount;

    @Column(name = "insured_items", columnDefinition = "TEXT")
    private String insuredItems; // JSON字符串

    @Column(name = "sum_assured", nullable = false)
    private Double sumAssured;

    @Column(nullable = false)
    private Double premium;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "purchase_channel")
    private PurchaseChannel purchaseChannel = PurchaseChannel.ONLINE;

    @Enumerated(EnumType.STRING)
    private PolicyStatus status = PolicyStatus.ACTIVE;

    @Column(name = "claim_count")
    private Integer claimCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PurchaseChannel {
        ONLINE, OFFLINE
    }

    public enum PolicyStatus {
        PENDING_PAYMENT, ACTIVE, EXPIRED, CANCELLED
    }
}