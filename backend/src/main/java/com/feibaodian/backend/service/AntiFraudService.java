package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.FraudCase;
import com.feibaodian.backend.entity.FraudCategory;
import com.feibaodian.backend.entity.FraudTip;
import com.feibaodian.backend.repository.FraudCaseRepository;
import com.feibaodian.backend.repository.FraudCategoryRepository;
import com.feibaodian.backend.repository.FraudTipRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AntiFraudService {

    private final FraudCategoryRepository categoryRepository;
    private final FraudTipRepository tipRepository;
    private final FraudCaseRepository caseRepository;

    // ===== 诈骗分类 =====

    public List<FraudCategory> getAllCategories() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrderDesc();
    }

    public Optional<FraudCategory> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    // ===== 防骗技巧 =====

    public List<FraudTip> getAllTips() {
        return tipRepository.findByIsActiveTrueOrderBySortOrderAsc();
    }

    public Optional<FraudTip> getTipById(Long id) {
        return tipRepository.findById(id);
    }

    // ===== 诈骗案例 =====

    public Page<FraudCase> getCases(String fraudType, Pageable pageable) {
        if (fraudType != null && !fraudType.isEmpty()) {
            return caseRepository.findByFraudTypeAndIsActiveTrueOrderByCreatedAtDesc(fraudType, pageable);
        }
        return caseRepository.findByIsActiveTrueOrderByCreatedAtDesc(pageable);
    }

    public Optional<FraudCase> getCaseById(Long id) {
        return caseRepository.findById(id);
    }

    public Page<FraudCase> searchCases(String keyword, Pageable pageable) {
        return caseRepository.searchByKeyword(keyword, pageable);
    }
}
