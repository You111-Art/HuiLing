package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.CreatePolicyRequest;
import com.feibaodian.backend.dto.PolicyDetailResponse;
import com.feibaodian.backend.dto.PolicyListResponse;
import com.feibaodian.backend.dto.SubmitClaimRequest;
import com.feibaodian.backend.dto.UpdateClaimStatusRequest;
import com.feibaodian.backend.entity.InsuranceClaim;
import com.feibaodian.backend.entity.InsurancePolicy;
import com.feibaodian.backend.entity.InsuranceProduct;
import com.feibaodian.backend.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/insurance")
@RequiredArgsConstructor
@Validated
public class InsuranceController {

    private final InsuranceService insuranceService;

    /**
     * 产品列表
     */
    @GetMapping("/products")
    public ApiResponse<Page<InsuranceProduct>> getProducts(
            @RequestParam(required = false) InsuranceProduct.Category category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "sortOrder") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<InsuranceProduct> products = insuranceService.getProducts(category, pageable);
            return ApiResponse.success(products);
        } catch (Exception e) {
            log.error("获取保险产品列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取保险产品列表失败: " + e.getMessage());
        }
    }

    /**
     * 产品详情
     */
    @GetMapping("/products/{id}")
    public ApiResponse<InsuranceProduct> getProduct(@PathVariable Long id) {
        try {
            InsuranceProduct product = insuranceService.getProduct(id)
                    .orElseThrow(() -> new RuntimeException("保险产品不存在"));
            return ApiResponse.success(product);
        } catch (Exception e) {
            log.error("获取保险产品详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取保险产品详情失败: " + e.getMessage());
        }
    }

    /**
     * 创建保单
     */
    @PostMapping("/policies")
    public ApiResponse<PolicyListResponse> createPolicy(@Valid @RequestBody CreatePolicyRequest req) {
        log.info("收到创建保单请求: {}", req);
        try {
            // 验证请求参数
            if (req.getProductId() == null) {
                log.error("产品ID不能为空");
                return ApiResponse.error("产品ID不能为空");
            }
            if (req.getUserId() == null) {
                log.error("用户ID不能为空");
                return ApiResponse.error("用户ID不能为空");
            }
            
            log.info("开始创建保单，产品ID: {}, 用户ID: {}", req.getProductId(), req.getUserId());
            InsurancePolicy policy = insuranceService.createPolicy(req);
            log.info("保单创建成功，保单号: {}", policy.getPolicyNumber());
            
            // 转换为DTO返回
            PolicyListResponse response = PolicyListResponse.fromEntity(policy);
            return ApiResponse.success("保单创建成功", response);
        } catch (Exception e) {
            log.error("创建保单失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建保单失败: " + e.getMessage());
        }
    }

    /**
     * 查询用户保单
     */
    @GetMapping("/policies")
    public ApiResponse<Page<PolicyListResponse>> listPoliciesByUser(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<InsurancePolicy> policies = insuranceService.listPoliciesByUser(userId, pageable);
            
            // 转换为DTO
            Page<PolicyListResponse> policyResponses = policies.map(PolicyListResponse::fromEntity);
            
            return ApiResponse.success(policyResponses);
        } catch (Exception e) {
            log.error("查询用户保单失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询用户保单失败: " + e.getMessage());
        }
    }

    /**
     * 保单详情
     */
    @GetMapping("/policies/{id}")
    public ApiResponse<PolicyDetailResponse> getPolicyDetail(@PathVariable Long id) {
        try {
            PolicyDetailResponse detail = insuranceService.getPolicyDetail(id)
                    .orElseThrow(() -> new RuntimeException("保单不存在"));
            return ApiResponse.success(detail);
        } catch (Exception e) {
            log.error("获取保单详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取保单详情失败: " + e.getMessage());
        }
    }

    /**
     * 续保
     */
    @PostMapping("/policies/{id}/renew")
    public ApiResponse<InsurancePolicy> renewPolicy(@PathVariable Long id) {
        try {
            InsurancePolicy policy = insuranceService.renewPolicy(id);
            return ApiResponse.success("续保成功", policy);
        } catch (Exception e) {
            log.error("续保失败: {}", e.getMessage(), e);
            return ApiResponse.error("续保失败: " + e.getMessage());
        }
    }

    /**
     * 提交理赔
     */
    @PostMapping("/claims")
    public ApiResponse<InsuranceClaim> submitClaim(@Valid @RequestBody SubmitClaimRequest req) {
        try {
            InsuranceClaim claim = insuranceService.submitClaim(req);
            return ApiResponse.success("理赔提交成功", claim);
        } catch (Exception e) {
            log.error("提交理赔失败: {}", e.getMessage(), e);
            return ApiResponse.error("提交理赔失败: " + e.getMessage());
        }
    }

    /**
     * 查询用户理赔
     */
    @GetMapping("/claims")
    public ApiResponse<Page<InsuranceClaim>> listClaimsByUser(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<InsuranceClaim> claims = insuranceService.listClaimsByUser(userId, pageable);
            return ApiResponse.success(claims);
        } catch (Exception e) {
            log.error("查询用户理赔失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询用户理赔失败: " + e.getMessage());
        }
    }

    /**
     * 管理员更新理赔状态
     */
    @PutMapping("/claims/{id}/status")
    public ApiResponse<InsuranceClaim> updateClaimStatus(@PathVariable Long id,
                                                         @Valid @RequestBody UpdateClaimStatusRequest req) {
        try {
            InsuranceClaim claim = insuranceService.adminUpdateClaimStatus(id, req);
            return ApiResponse.success("更新理赔状态成功", claim);
        } catch (Exception e) {
            log.error("更新理赔状态失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新理赔状态失败: " + e.getMessage());
        }
    }
}