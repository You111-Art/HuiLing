package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.FraudCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudCaseRepository extends JpaRepository<FraudCase, Long> {

    Page<FraudCase> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    Page<FraudCase> findByFraudTypeAndIsActiveTrueOrderByCreatedAtDesc(String fraudType, Pageable pageable);

    @Query("SELECT c FROM FraudCase c WHERE c.isActive = true AND " +
           "(c.title LIKE %:keyword% OR c.summary LIKE %:keyword% OR c.fraudType LIKE %:keyword%)")
    Page<FraudCase> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /** 统计指定诈骗类型的案例数量（用于删除分类前的引用检查） */
    long countByFraudType(String fraudType);
}
