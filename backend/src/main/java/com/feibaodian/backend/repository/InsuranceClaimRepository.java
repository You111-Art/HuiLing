package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.InsuranceClaim;
import com.feibaodian.backend.entity.InsuranceClaim.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, Long> {

    Page<InsuranceClaim> findByPolicy_Id(Long policyId, Pageable pageable);

    Page<InsuranceClaim> findByPolicy_User_Id(Long userId, Pageable pageable);

    Page<InsuranceClaim> findByStatus(ClaimStatus status, Pageable pageable);
}