package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.InsurancePolicy;
import com.feibaodian.backend.entity.InsurancePolicy.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, Long> {

    Page<InsurancePolicy> findByUser_Id(Long userId, Pageable pageable);

    Optional<InsurancePolicy> findByPolicyNumber(String policyNumber);

    Page<InsurancePolicy> findByStatus(PolicyStatus status, Pageable pageable);
}