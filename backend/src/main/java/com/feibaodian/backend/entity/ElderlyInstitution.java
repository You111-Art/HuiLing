package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "elderly_institutions")
public class ElderlyInstitution {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(nullable = false, length = 50)
    private String type; // 综合型、医养结合、社区型
    
    @Column(nullable = false, length = 200)
    private String address;
    
    @Column(nullable = false, length = 20)
    private String phone;
    
    @Column(name = "contact_person", length = 50)
    private String contactPerson;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(precision = 3, scale = 1)
    private BigDecimal rating = BigDecimal.ZERO;
    
    @Column(name = "bed_count")
    private Integer bedCount = 0;
    
    @Column(name = "available_beds")
    private Integer availableBeds = 0;
    
    @Column(name = "price_range", length = 100)
    private String priceRange;
    
    @ElementCollection
    @CollectionTable(name = "institution_features", joinColumns = @JoinColumn(name = "institution_id"))
    @Column(name = "feature")
    private List<String> features;
    
    @ElementCollection
    @CollectionTable(name = "institution_images", joinColumns = @JoinColumn(name = "institution_id"))
    @Column(name = "image_url")
    private List<String> images;
    
    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;
    
    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;
    
    @Enumerated(EnumType.STRING)
    private InstitutionStatus status = InstitutionStatus.AVAILABLE;
    
    @Column(name = "license_number", length = 100)
    private String licenseNumber;
    
    @Column(name = "established_date")
    private LocalDate establishedDate;
    
    @Column(name = "staff_count")
    private Integer staffCount = 0;
    
    @Column(name = "medical_services")
    private Boolean medicalServices = false;
    
    @Column(name = "rehabilitation_services")
    private Boolean rehabilitationServices = false;
    
    @Column(name = "meal_services")
    private Boolean mealServices = false;
    
    @Column(name = "entertainment_services")
    private Boolean entertainmentServices = false;
    
    @Column(name = "operating_hours", length = 100)
    private String operatingHours;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum InstitutionStatus {
        AVAILABLE, LIMITED, FULL, CLOSED
    }
}
