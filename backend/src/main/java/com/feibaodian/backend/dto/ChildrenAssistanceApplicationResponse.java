package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.ChildrenAssistanceApplication;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 儿童帮扶申请响应DTO
 */
@Data
public class ChildrenAssistanceApplicationResponse {

    private Long id;
    private String applicationNo;
    private String childName;
    private Integer childAge;
    private String guardianName;
    private String guardianPhone;
    private String familyAddress;
    private String programType;
    private String situationDescription;
    private String status;
    private String statusText;
    private String statusRemark;
    private LocalDateTime reviewTime;
    private String reviewerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 从实体转换为响应DTO
     */
    public static ChildrenAssistanceApplicationResponse fromEntity(ChildrenAssistanceApplication entity) {
        ChildrenAssistanceApplicationResponse response = new ChildrenAssistanceApplicationResponse();
        response.setId(entity.getId());
        response.setApplicationNo(entity.getApplicationNo());
        response.setChildName(entity.getChildName());
        response.setChildAge(entity.getChildAge());
        response.setGuardianName(entity.getGuardianName());
        response.setGuardianPhone(entity.getGuardianPhone());
        response.setFamilyAddress(entity.getFamilyAddress());
        response.setProgramType(entity.getProgramType());
        response.setSituationDescription(entity.getSituationDescription());
        response.setStatus(entity.getStatus().name());
        response.setStatusText(entity.getStatus().getDescription());
        response.setStatusRemark(entity.getStatusRemark());
        response.setReviewTime(entity.getReviewTime());
        response.setReviewerName(entity.getReviewerName());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
