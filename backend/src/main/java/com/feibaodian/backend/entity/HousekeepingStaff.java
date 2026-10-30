package com.feibaodian.backend.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "housekeeping_staff")
@EqualsAndHashCode(callSuper = false)
public class HousekeepingStaff {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "company_id", nullable = false)
    private Long companyId;
    
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    
    @Column(name = "avatar", length = 500)
    private String avatar;
    
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;
    
    @Column(name = "age")
    private Integer age;
    
    @Column(name = "experience_years")
    private Integer experienceYears = 0;
    
    @Column(name = "specialties", columnDefinition = "JSON")
    private String specialties;
    
    @Column(name = "certifications", columnDefinition = "JSON")
    private String certifications;
    
    @Column(name = "rating", precision = 3, scale = 1)
    private BigDecimal rating = BigDecimal.ZERO;
    
    @Column(name = "service_count")
    private Integer serviceCount = 0;
    
    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;
    
    @Column(name = "id_card", length = 20)
    private String idCard;
    
    @Column(name = "health_certificate", length = 100)
    private String healthCertificate;
    
    @Column(name = "background_check")
    private Boolean backgroundCheck = false;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StaffStatus status = StaffStatus.ACTIVE;
    
    @Column(name = "hourly_rate", precision = 8, scale = 2)
    private BigDecimal hourlyRate;
    
    @Column(name = "available_hours", columnDefinition = "JSON")
    private String availableHours;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", insertable = false, updatable = false)
    @JsonIgnore
    private HousekeepingCompany company;
    
    public enum Gender {
        MALE,
        FEMALE
    }
    
    public enum StaffStatus {
        ACTIVE,
        INACTIVE,
        BUSY,
        ON_LEAVE
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
