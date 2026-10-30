package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "elderly_appointments")
public class ElderlyAppointment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "appointment_no", unique = true, length = 32)
    private String appointmentNo;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "service_type", nullable = false, length = 50)
    private String serviceType; // 居家养老、社区养老、机构养老、医养结合
    
    @Column(name = "institution_id")
    private Long institutionId;
    
    @Column(name = "institution_name", nullable = false, length = 100)
    private String institutionName;
    
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;
    
    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;
    
    @Column(name = "applicant_name", nullable = false, length = 50)
    private String applicantName;
    
    @Column(name = "applicant_phone", nullable = false, length = 20)
    private String applicantPhone;
    
    @Column(name = "applicant_address", nullable = false, length = 200)
    private String applicantAddress;
    
    @Column(name = "elder_name", nullable = false, length = 50)
    private String elderName;
    
    @Column(name = "elder_age", nullable = false)
    private Integer elderAge;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "elder_gender", nullable = false)
    private Gender elderGender;
    
    @Column(name = "elder_health_status", nullable = false, length = 50)
    private String elderHealthStatus;
    
    @Column(columnDefinition = "TEXT")
    private String remark;
    
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.PENDING;
    
    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;
    
    @Column(name = "complete_time")
    private LocalDateTime completeTime;
    
    @Column(name = "cancel_time")
    private LocalDateTime cancelTime;
    
    @Column(name = "cancel_reason", length = 200)
    private String cancelReason;
    
    @Column(name = "staff_id")
    private Long staffId;
    
    @Column(name = "staff_name", length = 50)
    private String staffName;
    
    @Column(columnDefinition = "TEXT")
    private String feedback;
    
    @Column(precision = 3, scale = 1)
    private BigDecimal rating;
    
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
    
    // 关联机构
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id", insertable = false, updatable = false)
    private ElderlyInstitution institution;
    
    public enum Gender {
        MALE, FEMALE
    }
    
    public enum AppointmentStatus {
        PENDING, CONFIRMED, COMPLETED, CANCELLED
    }
}
