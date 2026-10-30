package com.feibaodian.backend.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Entity
@Table(name = "housekeeping_companies")
@EqualsAndHashCode(callSuper = false)
public class HousekeepingCompany {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "logo", length = 500)
    private String logo;
    
    @Column(name = "contact_person", nullable = false, length = 50)
    private String contactPerson;
    
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;
    
    @Column(name = "work_time", length = 100)
    private String workTime;
    
    @Column(name = "address", nullable = false, length = 200)
    private String address;
    
    @Column(name = "rating", precision = 3, scale = 1)
    private BigDecimal rating = BigDecimal.ZERO;
    
    @Column(name = "order_count")
    private Integer orderCount = 0;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "license_number", length = 100)
    private String licenseNumber;
    
    @Column(name = "established_date")
    private LocalDate establishedDate;
    
    @Column(name = "staff_count")
    private Integer staffCount = 0;
    
    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;
    
    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CompanyStatus status = CompanyStatus.ACTIVE;
    
    @Column(name = "verified")
    private Boolean verified = false;
    
    @Column(name = "hourly_rate", precision = 8, scale = 2)
    private BigDecimal hourlyRate = new BigDecimal("50.00");
    
    @Column(name = "service_areas", columnDefinition = "TEXT")
    private String serviceAreas;
    
    @Column(name = "business_hours", length = 100)
    private String businessHours = "08:00-20:00";
    
    @Column(name = "min_service_hours")
    private Integer minServiceHours = 2;
    
    @Column(name = "advance_booking_days")
    private Integer advanceBookingDays = 1;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联关系
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnore
    private Set<CompanyService> services;
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnore
    private Set<CompanyImage> images;
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnore
    private Set<HousekeepingStaff> staff;
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnore
    private Set<HousekeepingServiceArea> serviceAreaList;
    
    public enum CompanyStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED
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