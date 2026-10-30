package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.RecruitmentJob;
import com.feibaodian.backend.service.RecruitmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/recruitment")
@RequiredArgsConstructor
public class RecruitmentController {
    
    private final RecruitmentService recruitmentService;
    
    /**
     * 获取职位列表
     */
    @GetMapping("/jobs")
    public ApiResponse<Page<RecruitmentJob>> getJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) RecruitmentJob.JobType jobType,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) RecruitmentJob.JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "publishTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<RecruitmentJob> jobs = recruitmentService.getJobs(keyword, category, jobType, location, status, pageable);
            return ApiResponse.success(jobs);
        } catch (Exception e) {
            log.error("获取职位列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取职位列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取活跃的职位
     */
    @GetMapping("/jobs/active")
    public ApiResponse<Page<RecruitmentJob>> getActiveJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<RecruitmentJob> jobs = recruitmentService.getActiveJobs(pageable);
            return ApiResponse.success(jobs);
        } catch (Exception e) {
            log.error("获取活跃职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取活跃职位失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据分类获取职位
     */
    @GetMapping("/jobs/category/{category}")
    public ApiResponse<Page<RecruitmentJob>> getJobsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<RecruitmentJob> jobs = recruitmentService.getJobsByCategory(category, pageable);
            return ApiResponse.success(jobs);
        } catch (Exception e) {
            log.error("按分类获取职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("按分类获取职位失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据工作类型获取职位
     */
    @GetMapping("/jobs/type/{jobType}")
    public ApiResponse<Page<RecruitmentJob>> getJobsByType(
            @PathVariable RecruitmentJob.JobType jobType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<RecruitmentJob> jobs = recruitmentService.getJobsByType(jobType, pageable);
            return ApiResponse.success(jobs);
        } catch (Exception e) {
            log.error("按工作类型获取职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("按工作类型获取职位失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据地点获取职位
     */
    @GetMapping("/jobs/location")
    public ApiResponse<Page<RecruitmentJob>> getJobsByLocation(
            @RequestParam String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<RecruitmentJob> jobs = recruitmentService.getJobsByLocation(location, pageable);
            return ApiResponse.success(jobs);
        } catch (Exception e) {
            log.error("按地点获取职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("按地点获取职位失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取紧急招聘职位
     */
    @GetMapping("/jobs/urgent")
    public ApiResponse<Page<RecruitmentJob>> getUrgentJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<RecruitmentJob> jobs = recruitmentService.getUrgentJobs(pageable);
            return ApiResponse.success(jobs);
        } catch (Exception e) {
            log.error("获取紧急招聘职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取紧急招聘职位失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取已认证的职位
     */
    @GetMapping("/jobs/verified")
    public ApiResponse<Page<RecruitmentJob>> getVerifiedJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishTime"));
            Page<RecruitmentJob> jobs = recruitmentService.getVerifiedJobs(pageable);
            return ApiResponse.success(jobs);
        } catch (Exception e) {
            log.error("获取已认证职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取已认证职位失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取职位详情
     */
    @GetMapping("/jobs/{id}")
    public ApiResponse<RecruitmentJob> getJobById(@PathVariable Long id) {
        try {
            RecruitmentJob job = recruitmentService.getJobById(id)
                    .orElseThrow(() -> new RuntimeException("职位不存在"));
            return ApiResponse.success(job);
        } catch (Exception e) {
            log.error("获取职位详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取职位详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 申请职位（增加申请次数）
     */
    @PostMapping("/jobs/{id}/apply")
    public ApiResponse<Void> applyJob(@PathVariable Long id) {
        try {
            recruitmentService.incrementApplyCount(id);
            return ApiResponse.success("申请成功", null);
        } catch (Exception e) {
            log.error("申请职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("申请职位失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建新职位
     */
    @PostMapping("/jobs")
    public ApiResponse<RecruitmentJob> createJob(@RequestBody RecruitmentJob job) {
        try {
            RecruitmentJob createdJob = recruitmentService.createJob(job);
            return ApiResponse.success("职位创建成功", createdJob);
        } catch (Exception e) {
            log.error("创建职位失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建职位失败: " + e.getMessage());
        }
    }
}
