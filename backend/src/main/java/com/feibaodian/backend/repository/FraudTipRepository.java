package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.FraudTip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudTipRepository extends JpaRepository<FraudTip, Long> {
    List<FraudTip> findByIsActiveTrueOrderBySortOrderAsc();
}
