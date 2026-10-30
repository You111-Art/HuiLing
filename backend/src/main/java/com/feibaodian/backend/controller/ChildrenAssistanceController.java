package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.ChildrenAssistanceApplicationRequest;
import com.feibaodian.backend.dto.ChildrenAssistanceApplicationResponse;
import com.feibaodian.backend.dto.ChildrenAssistanceListResponse;
import com.feibaodian.backend.service.ChildrenAssistanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 儿童帮扶申请控制器
 */
@Slf4j
@RestController
@RequestMapping("/children-assistance")
@RequiredArgsConstructor
public class ChildrenAssistanceController {

    private final ChildrenAssistanceService childrenAssistanceService;

    /**
     * 测试Controller是否工作的简单端点
     */
    @GetMapping("/test")
    public ApiResponse<String> testController() {
        log.info("ChildrenAssistanceController测试端点被调用");
        return ApiResponse.success("ChildrenAssistanceController工作正常！");
    }

    /**
     * 提交申请
     */
    @PostMapping("/submit")
    public ApiResponse<ChildrenAssistanceApplicationResponse> submitApplication(
            @RequestHeader("User-Id") Long userId,
            @Valid @RequestBody ChildrenAssistanceApplicationRequest request) {
        
        log.info("接收到儿童帮扶申请，用户ID：{}，请求数据：{}", userId, request);
        
        try {
            // 验证必要字段
            if (request.getChildName() == null || request.getChildName().trim().isEmpty()) {
                log.error("儿童姓名为空");
                return ApiResponse.error("儿童姓名不能为空");
            }
            if (request.getGuardianName() == null || request.getGuardianName().trim().isEmpty()) {
                log.error("监护人姓名为空");
                return ApiResponse.error("监护人姓名不能为空");
            }
            
            log.info("开始调用Service提交申请");
            ChildrenAssistanceApplicationResponse response = 
                    childrenAssistanceService.submitApplication(userId, request);
            log.info("申请提交成功，返回响应：{}", response);
            return ApiResponse.success("申请提交成功", response);
        } catch (Exception e) {
            log.error("提交申请失败，用户ID：{}，错误信息：{}", userId, e.getMessage(), e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取申请详情
     */
    @GetMapping("/{id}")
    public ApiResponse<ChildrenAssistanceApplicationResponse> getApplicationById(@PathVariable Long id) {
        try {
            ChildrenAssistanceApplicationResponse response = 
                    childrenAssistanceService.getApplicationById(id);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取申请详情失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据申请编号获取申请详情
     */
    @GetMapping("/application-no/{applicationNo}")
    public ApiResponse<ChildrenAssistanceApplicationResponse> getApplicationByNo(@PathVariable String applicationNo) {
        try {
            ChildrenAssistanceApplicationResponse response = 
                    childrenAssistanceService.getApplicationByNo(applicationNo);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取申请详情失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户的申请记录列表
     */
    @GetMapping("/my-applications")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> getUserApplications(
            @RequestHeader("User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("接收到获取申请记录请求，用户ID：{}，页码：{}，大小：{}", userId, page, size);
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getUserApplications(userId, pageable);
            log.info("成功获取用户{}的申请记录，总数：{}", userId, response.getTotalElements());
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取用户申请记录失败，用户ID：{}", userId, e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据状态获取用户的申请记录
     */
    @GetMapping("/my-applications/status/{status}")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> getUserApplicationsByStatus(
            @RequestHeader("User-Id") Long userId,
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getUserApplicationsByStatus(userId, status, pageable);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("根据状态获取用户申请记录失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据帮扶类型获取用户的申请记录
     */
    @GetMapping("/my-applications/program/{programType}")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> getUserApplicationsByProgram(
            @RequestHeader("User-Id") Long userId,
            @PathVariable String programType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getUserApplicationsByProgram(userId, programType, pageable);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("根据帮扶类型获取用户申请记录失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 检查用户是否可以申请指定类型的帮扶
     */
    @GetMapping("/check-eligibility/{programType}")
    public ApiResponse<Boolean> checkEligibility(
            @RequestHeader("User-Id") Long userId,
            @PathVariable String programType) {
        
        try {
            boolean canApply = childrenAssistanceService.canUserApplyForProgram(userId, programType);
            return ApiResponse.success(canApply);
        } catch (Exception e) {
            log.error("检查申请资格失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取用户申请次数
     */
    @GetMapping("/my-application-count")
    public ApiResponse<Long> getUserApplicationCount(@RequestHeader("User-Id") Long userId) {
        try {
            long count = childrenAssistanceService.getUserApplicationCount(userId);
            return ApiResponse.success(count);
        } catch (Exception e) {
            log.error("获取用户申请次数失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 验证申请编号是否存在
     */
    @GetMapping("/exists/{applicationNo}")
    public ApiResponse<Boolean> existsByApplicationNo(@PathVariable String applicationNo) {
        try {
            boolean exists = childrenAssistanceService.existsByApplicationNo(applicationNo);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            log.error("验证申请编号失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    // ==================== 管理员接口 ====================

    /**
     * 获取所有申请记录（管理员）
     */
    @GetMapping("/admin/all")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> getAllApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getAllApplications(pageable);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取所有申请记录失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 根据状态获取申请记录（管理员）
     */
    @GetMapping("/admin/status/{status}")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> getApplicationsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getApplicationsByStatus(status, pageable);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("根据状态获取申请记录失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 搜索申请记录（管理员）
     */
    @GetMapping("/admin/search")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> searchApplications(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.searchApplications(keyword, pageable);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("搜索申请记录失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 批准申请（管理员）
     */
    @PostMapping("/admin/{applicationId}/approve")
    public ApiResponse<ChildrenAssistanceApplicationResponse> approveApplication(
            @PathVariable Long applicationId,
            @RequestParam(required = false) String remark,
            @RequestHeader("Admin-Name") String adminName) {
        
        try {
            ChildrenAssistanceApplicationResponse response = 
                    childrenAssistanceService.approveApplication(applicationId, adminName, remark);
            return ApiResponse.success("申请已批准", response);
        } catch (Exception e) {
            log.error("批准申请失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 拒绝申请（管理员）
     */
    @PostMapping("/admin/{applicationId}/reject")
    public ApiResponse<ChildrenAssistanceApplicationResponse> rejectApplication(
            @PathVariable Long applicationId,
            @RequestParam String reason,
            @RequestHeader("Admin-Name") String adminName) {
        
        try {
            ChildrenAssistanceApplicationResponse response = 
                    childrenAssistanceService.rejectApplication(applicationId, reason, adminName);
            return ApiResponse.success("申请已拒绝", response);
        } catch (Exception e) {
            log.error("拒绝申请失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取申请统计信息（管理员）
     */
    @GetMapping("/admin/statistics")
    public ApiResponse<Map<String, Object>> getApplicationStatistics() {
        try {
            Map<String, Object> statistics = childrenAssistanceService.getApplicationStatistics();
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取申请统计信息失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取需要审核的申请（管理员）
     */
    @GetMapping("/admin/pending-review")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> getApplicationsForReview(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getApplicationsForReview(pageable);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取待审核申请失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }


    /**
     * 获取超期未审核的申请（管理员）
     */
    @GetMapping("/admin/overdue")
    public ApiResponse<List<ChildrenAssistanceListResponse>> getOverdueApplications(
            @RequestParam(defaultValue = "7") int days) {
        
        try {
            List<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getOverdueApplications(days);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取超期申请失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }


    /**
     * 根据时间范围获取申请记录（管理员）
     */
    @GetMapping("/admin/date-range")
    public ApiResponse<Page<ChildrenAssistanceListResponse>> getApplicationsByDateRange(
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            LocalDateTime end = LocalDateTime.parse(endTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            Pageable pageable = PageRequest.of(page, size);
            
            Page<ChildrenAssistanceListResponse> response = 
                    childrenAssistanceService.getApplicationsByDateRange(start, end, pageable);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("根据时间范围获取申请记录失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
}
