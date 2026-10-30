package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 职位投递申请实体
 */
@Data
@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 申请编号，唯一 */
    @Column(name = "application_no", unique = true, nullable = false, length = 30)
    private String applicationNo;

    /** 关联职位ID */
    @Column(name = "job_id", nullable = false)
    private Long jobId;

    /** 职位名称（冗余，方便查询展示） */
    @Column(name = "job_title", length = 100)
    private String jobTitle;

    /** 公司名称（冗余） */
    @Column(name = "company", length = 100)
    private String company;

    /** 投递用户ID（未登录时为 null） */
    @Column(name = "user_id")
    private Long userId;

    /** 申请人姓名 */
    @Column(name = "applicant_name", nullable = false, length = 50)
    private String applicantName;

    /** 申请人手机号 */
    @Column(name = "applicant_phone", nullable = false, length = 20)
    private String applicantPhone;

    /** 申请人邮箱 */
    @Column(name = "applicant_email", length = 100)
    private String applicantEmail;

    /** 自我介绍 */
    @Column(name = "introduction", columnDefinition = "TEXT")
    private String introduction;

    /** 简历文件名（原始文件名） */
    @Column(name = "resume_file_name", length = 200)
    private String resumeFileName;

    /** 简历文件存储路径（服务器相对路径） */
    @Column(name = "resume_file_path", length = 500)
    private String resumeFilePath;

    /** 简历文件大小（字节） */
    @Column(name = "resume_file_size")
    private Long resumeFileSize;

    /** 申请状态 */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    /** HR 反馈备注 */
    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    /** 面试时间 */
    @Column(name = "interview_time")
    private LocalDateTime interviewTime;

    /** 面试地点 */
    @Column(name = "interview_location", length = 200)
    private String interviewLocation;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum ApplicationStatus {
        /** 待回复 */
        PENDING,
        /** 已查看 */
        VIEWED,
        /** 面试邀请 */
        INTERVIEW,
        /** 已录用 */
        ACCEPTED,
        /** 未通过 */
        REJECTED,
        /** 已撤回 */
        WITHDRAWN
    }
}
