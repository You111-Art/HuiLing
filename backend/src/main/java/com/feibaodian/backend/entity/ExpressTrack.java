package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "express_tracks")
public class ExpressTrack {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "package_id", nullable = false)
    private Long packageId;
    
    @Column(name = "tracking_number", nullable = false, length = 50)
    private String trackingNumber;
    
    @Column(name = "track_time", nullable = false)
    private LocalDateTime trackTime;
    
    @Column(length = 100)
    private String location;
    
    @Column(nullable = false, length = 50)
    private String status;
    
    @Column(length = 50)
    private String operator;
    
    @Column(length = 20)
    private String phone;
    
    @Column(columnDefinition = "TEXT")
    private String remark;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // 关联包裹
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "package_id", insertable = false, updatable = false)
    private ExpressPackage expressPackage;
}
