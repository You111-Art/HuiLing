package com.feibaodian.backend.service.impl;

import com.feibaodian.backend.dto.ClaimMaterialDTO;
import com.feibaodian.backend.dto.CreatePolicyRequest;
import com.feibaodian.backend.dto.PolicyDetailResponse;
import com.feibaodian.backend.dto.SubmitClaimRequest;
import com.feibaodian.backend.dto.UpdateClaimStatusRequest;
import com.feibaodian.backend.entity.ClaimMaterial;
import com.feibaodian.backend.entity.InsuranceClaim;
import com.feibaodian.backend.entity.InsurancePolicy;
import com.feibaodian.backend.entity.InsuranceProduct;
import com.feibaodian.backend.entity.User;
import com.feibaodian.backend.repository.ClaimMaterialRepository;
import com.feibaodian.backend.repository.InsuranceClaimRepository;
import com.feibaodian.backend.repository.InsurancePolicyRepository;
import com.feibaodian.backend.repository.InsuranceProductRepository;
import com.feibaodian.backend.repository.UserRepository;
import com.feibaodian.backend.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 保险服务实现类
 */
@Slf4j
@Service("insuranceService")
@RequiredArgsConstructor
public class InsuranceServiceImpl implements InsuranceService {

    private final InsuranceProductRepository productRepository;
    private final InsurancePolicyRepository policyRepository;
    private final InsuranceClaimRepository claimRepository;
    private final ClaimMaterialRepository materialRepository;
    private final UserRepository userRepository;

    @Override
    public Page<InsuranceProduct> getProducts(InsuranceProduct.Category category, Pageable pageable) {
        if (category != null) {
            return productRepository.findByCategoryAndStatus(category, InsuranceProduct.ProductStatus.ACTIVE, pageable);
        }
        return productRepository.findByStatus(InsuranceProduct.ProductStatus.ACTIVE, pageable);
    }

    @Override
    public Optional<InsuranceProduct> getProduct(Long id) {
        return productRepository.findById(id);
    }

    @Override
    @Transactional
    public InsurancePolicy createPolicy(CreatePolicyRequest req) {
        // 验证产品存在
        InsuranceProduct product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("保险产品不存在"));

        // 验证用户存在
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 验证产品状态
        if (product.getStatus() != InsuranceProduct.ProductStatus.ACTIVE) {
            throw new RuntimeException("该保险产品已停售");
        }

        // 验证保险金额范围
        if (product.getCoverageAmountMin() != null && req.getSumAssured() < product.getCoverageAmountMin()) {
            throw new RuntimeException("保险金额不能低于最小保额：" + product.getCoverageAmountMin());
        }
        if (product.getCoverageAmountMax() != null && req.getSumAssured() > product.getCoverageAmountMax()) {
            throw new RuntimeException("保险金额不能超过最大保额：" + product.getCoverageAmountMax());
        }

        // 计算保费
        double premium = calculatePremium(product, req);

        // 创建保单
        InsurancePolicy policy = new InsurancePolicy();
        policy.setProduct(product);
        policy.setUser(user);
        policy.setPolicyNumber(generatePolicyNumber());
        policy.setInsuredName(req.getInsuredName());
        policy.setIdCard(req.getIdCard());
        policy.setPhone(req.getPhone());
        policy.setAddress(req.getAddress());
        policy.setFarmType(req.getFarmType());
        policy.setAreaSize(req.getAreaSize());
        policy.setLivestockCount(req.getLivestockCount());
        policy.setInsuredItems(req.getInsuredItems() == null ? null : toJson(req.getInsuredItems()));
        policy.setSumAssured(req.getSumAssured());
        policy.setPremium(premium);
        policy.setStartDate(req.getStartDate());
        policy.setEndDate(req.getEndDate());
        policy.setPurchaseChannel(InsurancePolicy.PurchaseChannel.ONLINE);
        policy.setStatus(InsurancePolicy.PolicyStatus.ACTIVE);

        InsurancePolicy saved = policyRepository.save(policy);
        log.info("创建保单成功, policyNumber={}, userId={}", saved.getPolicyNumber(), user.getId());
        return saved;
    }

    @Override
    public Page<InsurancePolicy> listPoliciesByUser(Long userId, Pageable pageable) {
        // 先使用普通查询获取保单
        Page<InsurancePolicy> policies = policyRepository.findByUser_Id(userId, pageable);
        
        // 手动触发懒加载，确保product被加载
        policies.getContent().forEach(policy -> {
            if (policy.getProduct() != null) {
                // 触发懒加载
                policy.getProduct().getName();
            }
        });
        
        return policies;
    }

    @Override
    public Optional<PolicyDetailResponse> getPolicyDetail(Long policyId) {
        Optional<InsurancePolicy> policyOpt = policyRepository.findById(policyId);
        if (!policyOpt.isPresent()) {
            return Optional.empty();
        }

        InsurancePolicy policy = policyOpt.get();
        PolicyDetailResponse response = PolicyDetailResponse.fromEntity(policy);

        // 获取理赔记录
        List<InsuranceClaim> claims = claimRepository.findByPolicy_Id(policyId, Pageable.unpaged()).getContent();
        List<PolicyDetailResponse.ClaimRecord> claimRecords = claims.stream()
                .map(this::convertToClaimRecord)
                .collect(Collectors.toList());
        response.setClaimRecords(claimRecords);

        return Optional.of(response);
    }

    @Override
    @Transactional
    public InsurancePolicy renewPolicy(Long policyId) {
        InsurancePolicy oldPolicy = policyRepository.findById(policyId)
                .orElseThrow(() -> new RuntimeException("保单不存在"));

        if (oldPolicy.getStatus() != InsurancePolicy.PolicyStatus.EXPIRED) {
            throw new RuntimeException("只有已到期的保单才能续保");
        }

        // 创建新保单
        InsurancePolicy newPolicy = new InsurancePolicy();
        newPolicy.setProduct(oldPolicy.getProduct());
        newPolicy.setUser(oldPolicy.getUser());
        newPolicy.setPolicyNumber(generatePolicyNumber());
        newPolicy.setInsuredName(oldPolicy.getInsuredName());
        newPolicy.setIdCard(oldPolicy.getIdCard());
        newPolicy.setPhone(oldPolicy.getPhone());
        newPolicy.setAddress(oldPolicy.getAddress());
        newPolicy.setFarmType(oldPolicy.getFarmType());
        newPolicy.setAreaSize(oldPolicy.getAreaSize());
        newPolicy.setLivestockCount(oldPolicy.getLivestockCount());
        newPolicy.setInsuredItems(oldPolicy.getInsuredItems());
        newPolicy.setSumAssured(oldPolicy.getSumAssured());
        newPolicy.setPremium(oldPolicy.getPremium());
        newPolicy.setStartDate(LocalDate.now());
        newPolicy.setEndDate(LocalDate.now().plusMonths(oldPolicy.getProduct().getTermMonths()));
        newPolicy.setPurchaseChannel(InsurancePolicy.PurchaseChannel.ONLINE);
        newPolicy.setStatus(InsurancePolicy.PolicyStatus.ACTIVE);

        InsurancePolicy saved = policyRepository.save(newPolicy);
        log.info("续保成功, 新保单号={}, 原保单号={}", saved.getPolicyNumber(), oldPolicy.getPolicyNumber());
        return saved;
    }

    @Override
    @Transactional
    public InsuranceClaim submitClaim(SubmitClaimRequest req) {
        InsurancePolicy policy = policyRepository.findById(req.getPolicyId())
                .orElseThrow(() -> new RuntimeException("保单不存在"));

        // 验证保单状态
        if (policy.getStatus() != InsurancePolicy.PolicyStatus.ACTIVE) {
            throw new RuntimeException("只有有效保单才能申请理赔");
        }

        // 验证事故日期
        if (req.getIncidentDate().isBefore(policy.getStartDate()) || 
            req.getIncidentDate().isAfter(policy.getEndDate())) {
            throw new RuntimeException("事故发生日期必须在保险期间内");
        }

        // 创建理赔申请
        InsuranceClaim claim = new InsuranceClaim();
        claim.setPolicy(policy);
        claim.setClaimNumber(generateClaimNumber());
        claim.setClaimType(req.getClaimType());
        claim.setIncidentDate(req.getIncidentDate());
        claim.setIncidentLocation(req.getIncidentLocation());
        claim.setLossDescription(req.getLossDescription());
        claim.setLossAmountEstimated(req.getLossAmountEstimated());
        claim.setStatus(InsuranceClaim.ClaimStatus.SUBMITTED);

        InsuranceClaim saved = claimRepository.save(claim);

        // 保存理赔材料
        if (req.getMaterials() != null && !req.getMaterials().isEmpty()) {
            for (ClaimMaterialDTO materialDTO : req.getMaterials()) {
                ClaimMaterial material = new ClaimMaterial();
                material.setClaim(saved);
                material.setMaterialType(materialDTO.getMaterialType());
                material.setUrl(materialDTO.getUrl());
                material.setDescription(materialDTO.getDescription());
                materialRepository.save(material);
            }
        }

        // 更新保单理赔次数
        policy.setClaimCount(policy.getClaimCount() + 1);
        policyRepository.save(policy);

        log.info("提交理赔成功, claimNumber={}, policyNumber={}", saved.getClaimNumber(), policy.getPolicyNumber());
        return saved;
    }

    @Override
    public Page<InsuranceClaim> listClaimsByUser(Long userId, Pageable pageable) {
        return claimRepository.findByPolicy_User_Id(userId, pageable);
    }

    @Override
    @Transactional
    public InsuranceClaim adminUpdateClaimStatus(Long claimId, UpdateClaimStatusRequest req) {
        InsuranceClaim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("理赔记录不存在"));

        claim.setStatus(req.getStatus());
        claim.setAuditNotes(req.getAuditNotes());
        claim.setPayoutAmount(req.getPayoutAmount());

        InsuranceClaim saved = claimRepository.save(claim);
        log.info("更新理赔状态成功, claimNumber={}, status={}", saved.getClaimNumber(), req.getStatus());
        return saved;
    }

    /**
     * 生成保单号
     */
    private String generatePolicyNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis() % 100000);
        return "NY" + date + timestamp;
    }

    /**
     * 生成理赔号
     */
    private String generateClaimNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String timestamp = String.valueOf(System.currentTimeMillis() % 100000);
        return "CL" + date + timestamp;
    }

    /**
     * 计算保费
     */
    private double calculatePremium(InsuranceProduct product, CreatePolicyRequest req) {
        double rate = product.getPremiumRate() == null ? 0.0 : product.getPremiumRate();
        InsuranceProduct.PremiumCalcMethod method = product.getPremiumCalcMethod();
        if (method == null) method = InsuranceProduct.PremiumCalcMethod.PERCENTAGE;

        switch (method) {
            case FIXED:
                return rate;
            case PER_AREA:
                return (req.getAreaSize() == null ? 0.0 : req.getAreaSize()) * rate;
            case PER_HEAD:
                return (req.getLivestockCount() == null ? 0.0 : req.getLivestockCount()) * rate;
            case PERCENTAGE:
            default:
                return (req.getSumAssured() == null ? 0.0 : req.getSumAssured()) * rate / 100.0;
        }
    }

    /**
     * 转换理赔记录
     */
    private PolicyDetailResponse.ClaimRecord convertToClaimRecord(InsuranceClaim claim) {
        PolicyDetailResponse.ClaimRecord record = new PolicyDetailResponse.ClaimRecord();
        record.setId(claim.getId());
        record.setClaimDate(claim.getCreatedAt().toLocalDate().toString());
        record.setReason(claim.getLossDescription());
        record.setAmount(claim.getPayoutAmount());
        record.setStatus(claim.getStatus().name().toLowerCase());
        record.setStatusText(getClaimStatusText(claim.getStatus()));
        return record;
    }

    /**
     * 获取理赔状态文本
     */
    private String getClaimStatusText(InsuranceClaim.ClaimStatus status) {
        switch (status) {
            case SUBMITTED: return "已提交";
            case UNDER_REVIEW: return "审核中";
            case APPROVED: return "已批准";
            case REJECTED: return "已拒绝";
            case PAID: return "已赔付";
            case CLOSED: return "已关闭";
            default: return "未知";
        }
    }

    /**
     * 简单的JSON转换
     */
    private String toJson(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append('"').append(list.get(i).replace("\"", "\\\"")).append('"');
            if (i < list.size() - 1) sb.append(',');
        }
        sb.append(']');
        return sb.toString();
    }
}
