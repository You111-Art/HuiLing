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
@Table(name = "venue_bookings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class VenueBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_number", nullable = false, unique = true, length = 32)
    private String bookingNumber;

    /** 预约用户ID，从 JWT token 中获取 */
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "venue_name", nullable = false, length = 100)
    private String venueName;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "time_slot", nullable = false, length = 50)
    private String timeSlot;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "people_count")
    private Integer peopleCount = 1;

    @Column(name = "purpose", length = 200)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum BookingStatus {
        PENDING,    // 待确认
        CONFIRMED,  // 已确认
        CANCELLED,  // 已取消
        COMPLETED   // 已完成
    }
}
