package com.feibaodian.backend.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "housekeeping_bookings")
@EqualsAndHashCode(callSuper = false)
public class HousekeepingBooking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "booking_no", unique = true, length = 32)
    private String bookingNo;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "company_id", nullable = false)
    private Long companyId;
    
    @Column(name = "service_type", nullable = false, length = 50)
    private String serviceType;
    
    @Column(name = "service_date", nullable = false)
    private LocalDate serviceDate;
    
    @Column(name = "service_time", nullable = false)
    private LocalTime serviceTime;
    
    @Column(name = "duration", nullable = false)
    private Integer duration;
    
    @Column(name = "contact_name", nullable = false, length = 50)
    private String contactName;
    
    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;
    
    @Column(name = "service_address", nullable = false, length = 200)
    private String serviceAddress;
    
    @Column(name = "special_requirements", columnDefinition = "TEXT")
    private String specialRequirements;
    
    @Column(name = "estimated_price", precision = 10, scale = 2)
    private BigDecimal estimatedPrice;
    
    @Column(name = "actual_price", precision = 10, scale = 2)
    private BigDecimal actualPrice;
    
    @Column(name = "service_fee", precision = 10, scale = 2)
    private BigDecimal serviceFee;
    
    @Column(name = "material_fee", precision = 10, scale = 2)
    private BigDecimal materialFee = BigDecimal.ZERO;
    
    @Column(name = "total_fee", precision = 10, scale = 2)
    private BigDecimal totalFee;
    
    @Column(name = "hourly_rate", precision = 8, scale = 2)
    private BigDecimal hourlyRate;
    
    @Column(name = "service_description", columnDefinition = "TEXT")
    private String serviceDescription;
    
    @Column(name = "urgent")
    private Boolean urgent = false;
    
    @Column(name = "urgent_fee", precision = 10, scale = 2)
    private BigDecimal urgentFee = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private BookingStatus status = BookingStatus.PENDING;
    
    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "cancel_time")
    private LocalDateTime cancelTime;
    
    @Column(name = "cancel_reason", length = 200)
    private String cancelReason;
    
    @Column(name = "staff_id")
    private Long staffId;
    
    @Column(name = "staff_name", length = 50)
    private String staffName;
    
    @Column(name = "staff_phone", length = 20)
    private String staffPhone;
    
    @Column(name = "rating", precision = 3, scale = 1)
    private BigDecimal rating;
    
    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
    
    @Column(name = "payment_time")
    private LocalDateTime paymentTime;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", insertable = false, updatable = false)
    private HousekeepingCompany company;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", insertable = false, updatable = false)
    private HousekeepingStaff staff;
    
    public enum BookingStatus {
        PENDING,      // 待确认
        CONFIRMED,    // 已确认
        IN_SERVICE,   // 服务中
        COMPLETED,    // 已完成
        CANCELLED     // 已取消
    }
    
    public enum PaymentStatus {
        UNPAID,       // 未支付
        PAID,         // 已支付
        REFUNDED      // 已退款
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (bookingNo == null) {
            bookingNo = generateBookingNo();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    private String generateBookingNo() {
        return "HK" + System.currentTimeMillis();
    }
}