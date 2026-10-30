package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "express_packages")
public class ExpressPackage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "tracking_number", unique = true, nullable = false, length = 50)
    private String trackingNumber;
    
    @Column(name = "company_code", nullable = false, length = 20)
    private String companyCode;
    
    @Column(name = "company_name", nullable = false, length = 50)
    private String companyName;
    
    @Column(name = "sender_name", length = 50)
    private String senderName;
    
    @Column(name = "sender_phone", length = 20)
    private String senderPhone;
    
    @Column(name = "sender_address", length = 200)
    private String senderAddress;
    
    @Column(name = "receiver_name", length = 50)
    private String receiverName;
    
    @Column(name = "receiver_phone", length = 20)
    private String receiverPhone;
    
    @Column(name = "receiver_address", length = 200)
    private String receiverAddress;
    
    @Enumerated(EnumType.STRING)
    private PackageStatus status = PackageStatus.PENDING;
    
    @Column(name = "status_text", length = 50)
    private String statusText;
    
    @Column(name = "current_location", length = 100)
    private String currentLocation;
    
    @Column(name = "estimated_delivery")
    private LocalDateTime estimatedDelivery;
    
    @Column(name = "actual_delivery")
    private LocalDateTime actualDelivery;
    
    @Column(precision = 8, scale = 3)
    private BigDecimal weight;
    
    @Column(precision = 10, scale = 3)
    private BigDecimal volume;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal freight;
    
    @Column(name = "insurance_value", precision = 10, scale = 2)
    private BigDecimal insuranceValue;
    
    @Column(name = "signature_person", length = 50)
    private String signaturePerson;
    
    @Column(name = "signature_time")
    private LocalDateTime signatureTime;
    
    @Column(columnDefinition = "TEXT")
    private String remark;
    
    @Column(name = "last_update")
    private LocalDateTime lastUpdate;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联用户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    public enum PackageStatus {
        PENDING, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, EXCEPTION, RETURNED
    }
}
