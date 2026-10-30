package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.InsurancePolicy;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 保单详情响应DTO
 */
@Data
public class PolicyDetailResponse {

    private Long id;
    private String policyNumber;
    private String productName;
    private String description;
    private String status;
    private String statusText;
    private Double area;
    private Double insuredAmount;
    private Double premiumAmount;
    private String coverage;
    private LocalDate purchaseTime;
    private LocalDate effectiveTime;
    private LocalDate expiryTime;
    private Long remainingDays;
    private InsuredInfo insuredInfo;
    private List<ClaimRecord> claimRecords;

    @Data
    public static class InsuredInfo {
        private String name;
        private String phone;
        private String address;
    }

    @Data
    public static class ClaimRecord {
        private Long id;
        private String claimDate;
        private String reason;
        private Double amount;
        private String status;
        private String statusText;
    }

    /**
     * 从实体转换为DTO
     */
    public static PolicyDetailResponse fromEntity(InsurancePolicy policy) {
        PolicyDetailResponse response = new PolicyDetailResponse();
        response.setId(policy.getId());
        response.setPolicyNumber(policy.getPolicyNumber());
        response.setProductName(policy.getProduct().getName());
        response.setDescription(policy.getProduct().getDescription());
        response.setStatus(policy.getStatus().name().toLowerCase());
        response.setStatusText(getStatusText(policy.getStatus()));
        response.setArea(policy.getAreaSize());
        response.setInsuredAmount(policy.getSumAssured());
        response.setPremiumAmount(policy.getPremium());
        response.setCoverage(String.join("、", policy.getProduct().getCoverageItems()));
        response.setPurchaseTime(policy.getCreatedAt().toLocalDate());
        response.setEffectiveTime(policy.getStartDate());
        response.setExpiryTime(policy.getEndDate());
        response.setRemainingDays(calculateRemainingDays(policy.getEndDate()));

        // 投保人信息
        InsuredInfo insuredInfo = new InsuredInfo();
        insuredInfo.setName(policy.getInsuredName());
        insuredInfo.setPhone(policy.getPhone());
        insuredInfo.setAddress(policy.getAddress());
        response.setInsuredInfo(insuredInfo);

        return response;
    }

    private static String getStatusText(InsurancePolicy.PolicyStatus status) {
        switch (status) {
            case ACTIVE: return "保障中";
            case EXPIRED: return "已到期";
            case CANCELLED: return "已取消";
            case PENDING_PAYMENT: return "待付款";
            default: return "未知";
        }
    }

    private static Long calculateRemainingDays(LocalDate endDate) {
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), endDate);
    }
}
