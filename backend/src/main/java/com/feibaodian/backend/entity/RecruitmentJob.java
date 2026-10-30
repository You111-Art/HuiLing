package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "recruitment_jobs")
public class RecruitmentJob {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String title;
    
    @Column(nullable = false, length = 100)
    private String company;
    
    @Column(name = "company_logo", length = 500)
    private String companyLogo;
    
    @Column(name = "salary_range", length = 50)
    private String salaryRange;
    
    @Column(nullable = false, length = 100)
    private String location;
    
    @Column(length = 50)
    private String experience;
    
    @Column(length = 50)
    private String education;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "job_type")
    private JobType jobType = JobType.FULL_TIME;
    
    @Column(nullable = false, length = 50)
    private String category;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ElementCollection
    @CollectionTable(name = "job_requirements", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "requirement")
    private List<String> requirements;
    
    @ElementCollection
    @CollectionTable(name = "job_benefits", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "benefit")
    private List<String> benefits;
    
    @Column(name = "contact_person", length = 50)
    private String contactPerson;
    
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;
    
    @Column(name = "contact_email", length = 100)
    private String contactEmail;
    
    @ElementCollection
    @CollectionTable(name = "company_info", joinColumns = @JoinColumn(name = "job_id"))
    @MapKeyColumn(name = "info_key")
    @Column(name = "info_value")
    private java.util.Map<String, String> companyInfo;
    
    @Column
    private Boolean urgent = false;
    
    @Column
    private Boolean verified = false;
    
    @Column(name = "view_count")
    private Integer viewCount = 0;
    
    @Column(name = "apply_count")
    private Integer applyCount = 0;
    
    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.ACTIVE;
    
    @Column(name = "publish_time")
    private LocalDateTime publishTime = LocalDateTime.now();
    
    @Column(name = "expire_time")
    private LocalDateTime expireTime;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum JobType {
        FULL_TIME, PART_TIME, INTERNSHIP, CONTRACT
    }
    
    public enum JobStatus {
        ACTIVE, PAUSED, CLOSED, EXPIRED
    }
}
