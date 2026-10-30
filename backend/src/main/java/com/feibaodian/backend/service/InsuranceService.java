package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.CreatePolicyRequest;
import com.feibaodian.backend.dto.PolicyDetailResponse;
import com.feibaodian.backend.dto.SubmitClaimRequest;
import com.feibaodian.backend.dto.UpdateClaimStatusRequest;
import com.feibaodian.backend.entity.InsuranceClaim;
import com.feibaodian.backend.entity.InsurancePolicy;
import com.feibaodian.backend.entity.InsuranceProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface InsuranceService {

    /**
     * 获取保险产品列表
     */
    Page<InsuranceProduct> getProducts(InsuranceProduct.Category category, Pageable pageable);

    /**
     * 获取保险产品详情
     */
    Optional<InsuranceProduct> getProduct(Long id);

    /**
     * 创建保单
     */
    InsurancePolicy createPolicy(CreatePolicyRequest req);

    /**
     * 查询用户保单列表
     */
    Page<InsurancePolicy> listPoliciesByUser(Long userId, Pageable pageable);

    /**
     * 获取保单详情
     */
    Optional<PolicyDetailResponse> getPolicyDetail(Long policyId);

    /**
     * 续保
     */
    InsurancePolicy renewPolicy(Long policyId);

    /**
     * 提交理赔申请
     */
    InsuranceClaim submitClaim(SubmitClaimRequest req);

    /**
     * 查询用户理赔记录
     */
    Page<InsuranceClaim> listClaimsByUser(Long userId, Pageable pageable);

    /**
     * 管理员更新理赔状态
     */
    InsuranceClaim adminUpdateClaimStatus(Long claimId, UpdateClaimStatusRequest req);
}