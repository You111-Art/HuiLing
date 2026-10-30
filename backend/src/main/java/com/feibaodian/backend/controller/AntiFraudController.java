package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.FraudCase;
import com.feibaodian.backend.entity.FraudCategory;
import com.feibaodian.backend.entity.FraudTip;
import com.feibaodian.backend.service.AntiFraudService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/anti-fraud")
@RequiredArgsConstructor
public class AntiFraudController {

    private final AntiFraudService antiFraudService;

    /** 获取所有诈骗分类 */
    @GetMapping("/categories")
    public ApiResponse<List<FraudCategory>> getCategories() {
        try {
            List<FraudCategory> categories = antiFraudService.getAllCategories();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取诈骗分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取诈骗分类失败: " + e.getMessage());
        }
    }

    /** 获取单个分类详情 */
    @GetMapping("/categories/{id}")
    public ApiResponse<FraudCategory> getCategoryById(@PathVariable Long id) {
        try {
            FraudCategory category = antiFraudService.getCategoryById(id)
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            return ApiResponse.success(category);
        } catch (Exception e) {
            log.error("获取分类详情失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /** 获取所有防骗技巧 */
    @GetMapping("/tips")
    public ApiResponse<List<FraudTip>> getTips() {
        try {
            List<FraudTip> tips = antiFraudService.getAllTips();
            return ApiResponse.success(tips);
        } catch (Exception e) {
            log.error("获取防骗技巧失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取防骗技巧失败: " + e.getMessage());
        }
    }

    /** 获取单个技巧详情 */
    @GetMapping("/tips/{id}")
    public ApiResponse<FraudTip> getTipById(@PathVariable Long id) {
        try {
            FraudTip tip = antiFraudService.getTipById(id)
                    .orElseThrow(() -> new RuntimeException("技巧不存在"));
            return ApiResponse.success(tip);
        } catch (Exception e) {
            log.error("获取技巧详情失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /** 获取诈骗案例列表（支持按类型筛选和分页） */
    @GetMapping("/cases")
    public ApiResponse<Page<FraudCase>> getCases(
            @RequestParam(required = false) String fraudType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<FraudCase> cases = antiFraudService.getCases(fraudType, pageable);
            return ApiResponse.success(cases);
        } catch (Exception e) {
            log.error("获取诈骗案例失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取诈骗案例失败: " + e.getMessage());
        }
    }

    /** 获取单个案例详情 */
    @GetMapping("/cases/{id}")
    public ApiResponse<FraudCase> getCaseById(@PathVariable Long id) {
        try {
            FraudCase fraudCase = antiFraudService.getCaseById(id)
                    .orElseThrow(() -> new RuntimeException("案例不存在"));
            return ApiResponse.success(fraudCase);
        } catch (Exception e) {
            log.error("获取案例详情失败: {}", e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /** 搜索案例和技巧 */
    @GetMapping("/search")
    public ApiResponse<Page<FraudCase>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<FraudCase> results = antiFraudService.searchCases(keyword, pageable);
            return ApiResponse.success(results);
        } catch (Exception e) {
            log.error("搜索失败: {}", e.getMessage(), e);
            return ApiResponse.error("搜索失败: " + e.getMessage());
        }
    }
}
