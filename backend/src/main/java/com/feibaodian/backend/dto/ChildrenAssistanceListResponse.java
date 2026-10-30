package com.feibaodian.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 儿童帮扶申请列表响应DTO
 */
@Data
public class ChildrenAssistanceListResponse {

    private Long id;
    private String applicationNo;
    private String childName;
    private Integer childAge;
    private String guardianName;
    private String guardianPhone;
    private String programType;
    private String status;
    private String statusText;
    private String statusRemark;
    private LocalDateTime reviewTime;
    private String reviewerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 添加状态相关的显示属性
    private String statusIcon;
    private String statusColor;
    private String statusBg;
}
