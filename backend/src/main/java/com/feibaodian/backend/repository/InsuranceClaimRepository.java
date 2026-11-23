package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.InsuranceClaim;
import com.feibaodian.backend.entity.InsuranceClaim.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, Long> {

    List<ClaimStatus> REVIEW_STATUSES = List.of(ClaimStatus.SUBMITTED, ClaimStatus.UNDER_REVIEW);

    long countByStatusIn(List<ClaimStatus> statuses);

    @Query("SELECT c.id AS id, c.claimNumber AS claimNumber, p.id AS policyId, u.id AS userId, " +
           "c.lossDescription AS lossDescription, c.lossAmountEstimated AS lossAmountEstimated, " +
           "c.payoutAmount AS payoutAmount, c.status AS status, c.auditNotes AS auditNotes, c.createdAt AS createdAt " +
           "FROM InsuranceClaim c JOIN c.policy p JOIN p.user u " +
           "WHERE (:userId IS NULL OR u.id = :userId) AND (:pendingOnly = false OR c.status IN :reviewStatuses) " +
           "ORDER BY c.createdAt DESC, c.id DESC")
    Page<AdminClaimRow> findForAdmin(@Param("userId") Long userId, @Param("pendingOnly") boolean pendingOnly,
                                    @Param("reviewStatuses") List<ClaimStatus> reviewStatuses, Pageable pageable);

    interface AdminClaimRow {
        Long getId();
        String getClaimNumber();
        Long getPolicyId();
        Long getUserId();
        String getLossDescription();
        Double getLossAmountEstimated();
        Double getPayoutAmount();
        ClaimStatus getStatus();
        String getAuditNotes();
        LocalDateTime getCreatedAt();
    }

    Page<InsuranceClaim> findByPolicy_Id(Long policyId, Pageable pageable);

    Page<InsuranceClaim> findByPolicy_User_Id(Long userId, Pageable pageable);

    Page<InsuranceClaim> findByStatus(ClaimStatus status, Pageable pageable);
}
