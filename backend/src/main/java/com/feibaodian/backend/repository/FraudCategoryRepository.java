package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.FraudCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudCategoryRepository extends JpaRepository<FraudCategory, Long> {
    List<FraudCategory> findByIsActiveTrueOrderBySortOrderDesc();
}
