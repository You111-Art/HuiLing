package com.feibaodian.backend.entity;

import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 儿童帮扶申请实体类
 */
@Data
@ToString
@Entity
@Table(name = "children_assistance_applications")
public class ChildrenAssistanceApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "application_no", unique = true, nullable = false, length = 32)
    private String applicationNo;

    @Column(name = "child_name", nullable = false, length = 50)
    private String childName;

    @Column(name = "child_age")
    private Integer childAge;

    @Column(name = "guardian_name", nullable = false, length = 50)
    private String guardianName;

    @Column(name = "guardian_phone", nullable = false, length = 20)
    private String guardianPhone;

    @Column(name = "family_address", nullable = false, length = 200)
    private String familyAddress;

    @Column(name = "program_type", nullable = false, length = 50)
    private String programType;

    @Column(name = "situation_description", nullable = false, columnDefinition = "TEXT")
    private String situationDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Column(name = "status_remark", length = 500)
    private String statusRemark;

    @Column(name = "review_time")
    private LocalDateTime reviewTime;

    @Column(name = "reviewer_name", length = 50)
    private String reviewerName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (applicationNo == null) {
            generateApplicationNo();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 生成申请编号
     */
    private void generateApplicationNo() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.valueOf((int)(Math.random() * 9000) + 1000);
        this.applicationNo = "CA" + timestamp.substring(timestamp.length() - 8) + random;
    }

    /**
     * 申请状态枚举
     */
    public enum ApplicationStatus {
        PENDING("待审核"),
        REVIEWING("审核中"),
        APPROVED("已通过"),
        REJECTED("已拒绝");

        private final String description;

        ApplicationStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
