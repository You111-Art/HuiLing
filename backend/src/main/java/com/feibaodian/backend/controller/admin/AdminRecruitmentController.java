package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.JobApplication;
import com.feibaodian.backend.repository.JobApplicationRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

/**
 * 招聘求职管理 Admin 接口（任务 6.5）
 *
 * PUT /admin/recruitment/applications/{id}/status — 更新求职申请状态
 * GET /admin/recruitment/applications             — 全量申请列表（管理员视角）
 */
@Slf4j
@RestController
@RequestMapping("/admin/recruitment")
@RequiredArgsConstructor
public class AdminRecruitmentController {

    private final JobApplicationRepository jobApplicationRepository;

    /**
     * 管理员查询全量求职申请列表
     * GET /admin/recruitment/applications?jobId=&status=&page=0&size=10
     */
    @GetMapping("/applications")
    public ApiResponse<Page<JobApplication>> listApplications(
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<JobApplication> result;
            if (jobId != null && status != null) {
                JobApplication.ApplicationStatus appStatus =
                        JobApplication.ApplicationStatus.valueOf(status.toUpperCase());
                result = jobApplicationRepository.findByJobIdAndStatus(jobId, appStatus, pageable);
            } else if (jobId != null) {
                result = jobApplicationRepository.findByJobId(jobId, pageable);
            } else if (status != null) {
                JobApplication.ApplicationStatus appStatus =
                        JobApplication.ApplicationStatus.valueOf(status.toUpperCase());
                result = jobApplicationRepository.findByStatus(appStatus, pageable);
            } else {
                result = jobApplicationRepository.findAll(pageable);
            }
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询求职申请列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    @Data
    public static class UpdateStatusRequest {
        private String status;
        private String feedback;
        private String interviewLocation;
        private String interviewTime; // ISO 格式字符串
    }

    /**
     * 更新求职申请状态
     * PUT /admin/recruitment/applications/{id}/status
     */
    @PutMapping("/applications/{id}/status")
    public ApiResponse<JobApplication> updateApplicationStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request) {
        try {
            JobApplication application = jobApplicationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("申请记录不存在"));

            JobApplication.ApplicationStatus newStatus =
                    JobApplication.ApplicationStatus.valueOf(request.getStatus().toUpperCase());
            application.setStatus(newStatus);

            if (request.getFeedback() != null) {
                application.setFeedback(request.getFeedback());
            }
            if (request.getInterviewLocation() != null) {
                application.setInterviewLocation(request.getInterviewLocation());
            }
            if (request.getInterviewTime() != null) {
                application.setInterviewTime(
                        java.time.LocalDateTime.parse(request.getInterviewTime()));
            }

            JobApplication saved = jobApplicationRepository.save(application);
            log.info("求职申请状态已更新: id={}, status={}", id, newStatus);
            return ApiResponse.success("状态更新成功", saved);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error("无效的状态值: " + request.getStatus() +
                    "，可选值: PENDING/VIEWED/INTERVIEW/ACCEPTED/REJECTED/WITHDRAWN");
        } catch (Exception e) {
            log.error("更新求职申请状态失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }
}
