package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 理赔材料实体
 */
@Data
@Entity
@Table(name = "claim_materials")
public class ClaimMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    private InsuranceClaim claim;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_type", nullable = false)
    private MaterialType materialType;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(length = 200)
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum MaterialType {
        PHOTO,          // 现场照片
        CERTIFICATE,    // 证明文件
        REPORT,         // 检测报告
        INVOICE,        // 发票
        OTHER           // 其他
    }
}
