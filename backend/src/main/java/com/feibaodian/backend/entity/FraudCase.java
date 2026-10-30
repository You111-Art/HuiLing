package com.feibaodian.backend.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 诈骗案例实体
 */
@Data
@Entity
@Table(name = "fraud_cases")
public class FraudCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 案例标题 */
    @Column(nullable = false, length = 200)
    private String title;

    /** 诈骗类型名称（如：电信诈骗） */
    @Column(name = "fraud_type", length = 50)
    private String fraudType;

    /** 类型CSS类名（如：telecom） */
    @Column(name = "type_class", length = 30)
    private String typeClass;

    /** 案例摘要 */
    @Column(length = 500)
    private String summary;

    /** 被骗金额描述 */
    @Column(length = 100)
    private String amount;

    /** 发生地点 */
    @Column(length = 100)
    private String location;

    /** 案例发生时间 */
    @Column(name = "case_date")
    private LocalDate caseDate;

    /** 风险等级：critical / high / medium / low */
    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    /** 标签列表 */
    @ElementCollection
    @CollectionTable(name = "fraud_case_tags", joinColumns = @JoinColumn(name = "case_id"))
    @Column(name = "tag", length = 50)
    private List<String> tags;

    /** 诈骗过程步骤 */
    @ElementCollection
    @CollectionTable(name = "fraud_case_process", joinColumns = @JoinColumn(name = "case_id"))
    @Column(name = "step", length = 500)
    @OrderColumn(name = "step_order")
    private List<String> process;

    /** 防范措施 */
    @ElementCollection
    @CollectionTable(name = "fraud_case_prevention", joinColumns = @JoinColumn(name = "case_id"))
    @Column(name = "measure", length = 500)
    @OrderColumn(name = "measure_order")
    private List<String> prevention;

    /** 特别警示 */
    @Column(length = 500)
    private String warning;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
