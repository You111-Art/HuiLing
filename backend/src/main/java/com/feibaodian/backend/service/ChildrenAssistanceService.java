package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.ChildrenAssistanceApplicationRequest;
import com.feibaodian.backend.dto.ChildrenAssistanceApplicationResponse;
import com.feibaodian.backend.dto.ChildrenAssistanceListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 儿童帮扶服务接口
 */
public interface ChildrenAssistanceService {

    /**
     * 提交申请
     */
    ChildrenAssistanceApplicationResponse submitApplication(Long userId, ChildrenAssistanceApplicationRequest request);

    /**
     * 根据ID获取申请详情
     */
    ChildrenAssistanceApplicationResponse getApplicationById(Long id);

    /**
     * 根据申请编号获取申请详情
     */
    ChildrenAssistanceApplicationResponse getApplicationByNo(String applicationNo);

    /**
     * 获取用户的申请记录列表
     */
    Page<ChildrenAssistanceListResponse> getUserApplications(Long userId, Pageable pageable);

    /**
     * 根据状态获取用户的申请记录
     */
    Page<ChildrenAssistanceListResponse> getUserApplicationsByStatus(
            Long userId, String status, Pageable pageable);

    /**
     * 根据帮扶类型获取用户的申请记录
     */
    Page<ChildrenAssistanceListResponse> getUserApplicationsByProgram(
            Long userId, String programType, Pageable pageable);

    /**
     * 获取所有申请记录（管理员用）
     */
    Page<ChildrenAssistanceListResponse> getAllApplications(Pageable pageable);

    /**
     * 根据状态获取申请记录（管理员用）
     */
    Page<ChildrenAssistanceListResponse> getApplicationsByStatus(String status, Pageable pageable);

    /**
     * 根据帮扶类型获取申请记录（管理员用）
     */
    Page<ChildrenAssistanceListResponse> getApplicationsByProgram(String programType, Pageable pageable);

    /**
     * 搜索申请记录
     */
    Page<ChildrenAssistanceListResponse> searchApplications(String keyword, Pageable pageable);

    /**
     * 审核申请
     */
    ChildrenAssistanceApplicationResponse reviewApplication(
            Long applicationId, String status, String remark, Long reviewerId, String reviewerName);

    /**
     * 批准申请
     */
    ChildrenAssistanceApplicationResponse approveApplication(
            Long applicationId, String reviewerName, String remark);

    /**
     * 拒绝申请
     */
    ChildrenAssistanceApplicationResponse rejectApplication(
            Long applicationId, String reason, String reviewerName);

    /**
     * 检查用户是否可以申请指定类型的帮扶
     */
    boolean canUserApplyForProgram(Long userId, String programType);

    /**
     * 获取申请统计信息
     */
    Map<String, Object> getApplicationStatistics();

    /**
     * 获取申请状态统计
     */
    Map<String, Long> getStatusStatistics();

    /**
     * 获取帮扶类型统计
     */
    Map<String, Long> getProgramTypeStatistics();

    /**
     * 获取需要审核的申请
     */
    Page<ChildrenAssistanceListResponse> getApplicationsForReview(Pageable pageable);

    /**
     * 获取超期未审核的申请
     */
    List<ChildrenAssistanceListResponse> getOverdueApplications(int days);

    /**
     * 根据时间范围获取申请记录
     */
    Page<ChildrenAssistanceListResponse> getApplicationsByDateRange(
            LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 验证申请编号是否存在
     */
    boolean existsByApplicationNo(String applicationNo);

    /**
     * 获取用户申请次数
     */
    long getUserApplicationCount(Long userId);

    /**
     * 获取监护人申请次数
     */
    long getGuardianApplicationCount(String guardianPhone);
}
