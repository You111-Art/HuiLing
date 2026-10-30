package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.InsurancePolicy;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PolicyListResponse {
    private Long id;
    private String policyNumber;
    private String productName;
    private String productCode;
    private String insuredName;
    private String phone;
    private String address;
    private String farmType;
    private Double areaSize;
    private Integer livestockCount;
    private Double sumAssured;
    private Double premium;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private String statusText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 产品信息
    private ProductInfo product;

    @Data
    public static class ProductInfo {
        private Long id;
        private String name;
        private String code;
        private String shortDesc;
        private String category;
        private String insurer;
        private String unit;
        private Integer termMonths;
    }

    public static PolicyListResponse fromEntity(InsurancePolicy policy) {
        PolicyListResponse response = new PolicyListResponse();
        response.setId(policy.getId());
        response.setPolicyNumber(policy.getPolicyNumber());
        response.setInsuredName(policy.getInsuredName());
        response.setPhone(policy.getPhone());
        response.setAddress(policy.getAddress());
        response.setFarmType(policy.getFarmType());
        response.setAreaSize(policy.getAreaSize());
        response.setLivestockCount(policy.getLivestockCount());
        response.setSumAssured(policy.getSumAssured());
        response.setPremium(policy.getPremium());
        response.setStartDate(policy.getStartDate());
        response.setEndDate(policy.getEndDate());
        response.setStatus(policy.getStatus().name());
        response.setStatusText(getStatusText(policy.getStatus()));
        response.setCreatedAt(policy.getCreatedAt());
        response.setUpdatedAt(policy.getUpdatedAt());

        // 设置产品信息
        if (policy.getProduct() != null) {
            ProductInfo productInfo = new ProductInfo();
            productInfo.setId(policy.getProduct().getId());
            productInfo.setName(policy.getProduct().getName());
            productInfo.setCode(policy.getProduct().getCode());
            productInfo.setShortDesc(policy.getProduct().getShortDesc());
            productInfo.setCategory(policy.getProduct().getCategory().name());
            productInfo.setInsurer(policy.getProduct().getInsurer());
            productInfo.setUnit(policy.getProduct().getUnit());
            productInfo.setTermMonths(policy.getProduct().getTermMonths());
            response.setProduct(productInfo);
            response.setProductName(policy.getProduct().getName());
            response.setProductCode(policy.getProduct().getCode());
        }

        return response;
    }

    private static String getStatusText(InsurancePolicy.PolicyStatus status) {
        switch (status) {
            case PENDING_PAYMENT:
                return "待支付";
            case ACTIVE:
                return "保障中";
            case EXPIRED:
                return "已过期";
            case CANCELLED:
                return "已取消";
            default:
                return "未知状态";
        }
    }
}
