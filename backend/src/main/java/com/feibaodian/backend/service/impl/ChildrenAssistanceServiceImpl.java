package com.feibaodian.backend.service.impl;

import com.feibaodian.backend.dto.ChildrenAssistanceApplicationRequest;
import com.feibaodian.backend.dto.ChildrenAssistanceApplicationResponse;
import com.feibaodian.backend.dto.ChildrenAssistanceListResponse;
import com.feibaodian.backend.entity.ChildrenAssistanceApplication;
import com.feibaodian.backend.repository.ChildrenAssistanceApplicationRepository;
import com.feibaodian.backend.service.ChildrenAssistanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 儿童帮扶服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChildrenAssistanceServiceImpl implements ChildrenAssistanceService {

    private final ChildrenAssistanceApplicationRepository applicationRepository;

    @Override
    @Transactional
    public ChildrenAssistanceApplicationResponse submitApplication(Long userId, ChildrenAssistanceApplicationRequest request) {
        log.info("用户{}提交儿童帮扶申请，帮扶类型：{}", userId, request.getProgramType());

        // 检查用户是否已有相同类型的有效申请
        boolean canApply = canUserApplyForProgram(userId, request.getProgramType());
        log.info("用户{}申请{}类型帮扶，是否可以申请：{}", userId, request.getProgramType(), canApply);
        
        if (!canApply) {
            log.warn("用户{}已有相同类型的申请正在处理中", userId);
            throw new RuntimeException("您已有相同类型的申请正在处理中，请勿重复申请");
        }

        // 创建申请记录
        ChildrenAssistanceApplication application = new ChildrenAssistanceApplication();
        log.info("开始复制申请数据：{}", request);
        
        BeanUtils.copyProperties(request, application);
        application.setUserId(userId);
        
        // 设置初始状态
        application.setStatus(ChildrenAssistanceApplication.ApplicationStatus.PENDING);
        
        log.info("准备保存申请记录，申请人：{}，儿童姓名：{}", application.getGuardianName(), application.getChildName());

        try {
            application = applicationRepository.save(application);
            log.info("申请保存成功，ID：{}，申请编号：{}", application.getId(), application.getApplicationNo());
        } catch (Exception e) {
            log.error("保存申请记录时发生错误", e);
            throw new RuntimeException("保存申请失败：" + e.getMessage());
        }

        return ChildrenAssistanceApplicationResponse.fromEntity(application);
    }

    @Override
    public ChildrenAssistanceApplicationResponse getApplicationById(Long id) {
        ChildrenAssistanceApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));
        return ChildrenAssistanceApplicationResponse.fromEntity(application);
    }

    @Override
    public ChildrenAssistanceApplicationResponse getApplicationByNo(String applicationNo) {
        ChildrenAssistanceApplication application = applicationRepository.findByApplicationNo(applicationNo)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));
        return ChildrenAssistanceApplicationResponse.fromEntity(application);
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getUserApplications(Long userId, Pageable pageable) {
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getUserApplicationsByStatus(Long userId, String status, Pageable pageable) {
        ChildrenAssistanceApplication.ApplicationStatus applicationStatus = 
                ChildrenAssistanceApplication.ApplicationStatus.valueOf(status);
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, applicationStatus, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getUserApplicationsByProgram(Long userId, String programType, Pageable pageable) {
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.findByUserIdAndProgramTypeOrderByCreatedAtDesc(userId, programType, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getAllApplications(Pageable pageable) {
        Page<ChildrenAssistanceApplication> applications = applicationRepository.findAll(pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getApplicationsByStatus(String status, Pageable pageable) {
        ChildrenAssistanceApplication.ApplicationStatus applicationStatus = 
                ChildrenAssistanceApplication.ApplicationStatus.valueOf(status);
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.findByStatusOrderByCreatedAtDesc(applicationStatus, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getApplicationsByProgram(String programType, Pageable pageable) {
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.findByProgramTypeOrderByCreatedAtDesc(programType, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public Page<ChildrenAssistanceListResponse> searchApplications(String keyword, Pageable pageable) {
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.searchApplications(keyword, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    @Transactional
    public ChildrenAssistanceApplicationResponse reviewApplication(Long applicationId, String status, String remark, Long reviewerId, String reviewerName) {
        ChildrenAssistanceApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));

        application.setStatus(ChildrenAssistanceApplication.ApplicationStatus.valueOf(status));
        application.setStatusRemark(remark);
        application.setReviewTime(LocalDateTime.now());
        application.setReviewerName(reviewerName);

        application = applicationRepository.save(application);
        log.info("申请{}审核完成，状态：{}", application.getApplicationNo(), status);

        return ChildrenAssistanceApplicationResponse.fromEntity(application);
    }

    @Override
    @Transactional
    public ChildrenAssistanceApplicationResponse approveApplication(Long applicationId, String reviewerName, String remark) {
        ChildrenAssistanceApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));

        application.setStatus(ChildrenAssistanceApplication.ApplicationStatus.APPROVED);
        application.setStatusRemark(remark);
        application.setReviewTime(LocalDateTime.now());
        application.setReviewerName(reviewerName);

        application = applicationRepository.save(application);
        log.info("申请{}已批准", application.getApplicationNo());

        return ChildrenAssistanceApplicationResponse.fromEntity(application);
    }

    @Override
    @Transactional
    public ChildrenAssistanceApplicationResponse rejectApplication(Long applicationId, String reason, String reviewerName) {
        ChildrenAssistanceApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));

        application.setStatus(ChildrenAssistanceApplication.ApplicationStatus.REJECTED);
        application.setStatusRemark(reason);
        application.setReviewTime(LocalDateTime.now());
        application.setReviewerName(reviewerName);

        application = applicationRepository.save(application);
        log.info("申请{}已拒绝，原因：{}", application.getApplicationNo(), reason);

        return ChildrenAssistanceApplicationResponse.fromEntity(application);
    }


    @Override
    public boolean canUserApplyForProgram(Long userId, String programType) {
        return !applicationRepository.existsActiveApplicationForUserAndProgram(userId, programType);
    }

    @Override
    public Map<String, Object> getApplicationStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        long totalCount = applicationRepository.count();
        statistics.put("totalCount", totalCount);
        
        Map<String, Long> statusStats = getStatusStatistics();
        statistics.put("statusStatistics", statusStats);
        
        Map<String, Long> programStats = getProgramTypeStatistics();
        statistics.put("programStatistics", programStats);
        
        return statistics;
    }

    @Override
    public Map<String, Long> getStatusStatistics() {
        List<Object[]> results = applicationRepository.countByStatus();
        Map<String, Long> statistics = new HashMap<>();
        for (Object[] result : results) {
            statistics.put(result[0].toString(), (Long) result[1]);
        }
        return statistics;
    }

    @Override
    public Map<String, Long> getProgramTypeStatistics() {
        List<Object[]> results = applicationRepository.countByProgramType();
        Map<String, Long> statistics = new HashMap<>();
        for (Object[] result : results) {
            statistics.put((String) result[0], (Long) result[1]);
        }
        return statistics;
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getApplicationsForReview(Pageable pageable) {
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.findByStatusInOrderByCreatedAtAsc(
                        ChildrenAssistanceApplicationRepository.REVIEW_STATUSES, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public List<ChildrenAssistanceListResponse> getOverdueApplications(int days) {
        LocalDateTime deadline = LocalDateTime.now().minusDays(days);
        List<ChildrenAssistanceApplication> applications = 
                applicationRepository.findOverdueApplications(deadline);
        return applications.stream()
                .map(this::convertToListResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ChildrenAssistanceListResponse> getApplicationsByDateRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        Page<ChildrenAssistanceApplication> applications = 
                applicationRepository.findByCreatedAtBetween(startTime, endTime, pageable);
        return applications.map(this::convertToListResponse);
    }

    @Override
    public boolean existsByApplicationNo(String applicationNo) {
        return applicationRepository.findByApplicationNo(applicationNo).isPresent();
    }

    @Override
    public long getUserApplicationCount(Long userId) {
        return applicationRepository.countByUserId(userId);
    }

    @Override
    public long getGuardianApplicationCount(String guardianPhone) {
        return applicationRepository.countByGuardianPhone(guardianPhone);
    }


    /**
     * 转换为列表响应DTO
     */
    private ChildrenAssistanceListResponse convertToListResponse(ChildrenAssistanceApplication application) {
        ChildrenAssistanceListResponse response = new ChildrenAssistanceListResponse();
        BeanUtils.copyProperties(application, response);
        
        response.setStatus(application.getStatus().name());
        response.setStatusText(application.getStatus().getDescription());

        // 设置状态图标和颜色
        setStatusDisplay(response, application.getStatus());
        
        return response;
    }

    /**
     * 设置状态显示属性
     */
    private void setStatusDisplay(ChildrenAssistanceListResponse response, ChildrenAssistanceApplication.ApplicationStatus status) {
        switch (status) {
            case PENDING:
                response.setStatusIcon("⏱");
                response.setStatusColor("#d63031");
                response.setStatusBg("#fff3cd");
                break;
            case REVIEWING:
                response.setStatusIcon("🔍");
                response.setStatusColor("#00b894");
                response.setStatusBg("#d4edda");
                break;
            case APPROVED:
                response.setStatusIcon("✅");
                response.setStatusColor("#0984e3");
                response.setStatusBg("#d1ecf1");
                break;
            case REJECTED:
                response.setStatusIcon("❌");
                response.setStatusColor("#e17055");
                response.setStatusBg("#f8d7da");
                break;
        }
    }
}
