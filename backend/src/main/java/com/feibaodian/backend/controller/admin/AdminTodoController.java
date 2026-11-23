package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.entity.ElderlyAppointment;
import com.feibaodian.backend.entity.HousekeepingBooking;
import com.feibaodian.backend.entity.JobApplication;
import com.feibaodian.backend.entity.VenueBooking;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.repository.ChildrenAssistanceApplicationRepository;
import com.feibaodian.backend.repository.ElderlyAppointmentRepository;
import com.feibaodian.backend.repository.HousekeepingBookingRepository;
import com.feibaodian.backend.repository.InsuranceClaimRepository;
import com.feibaodian.backend.repository.JobApplicationRepository;
import com.feibaodian.backend.repository.UserFeedbackRepository;
import com.feibaodian.backend.repository.VenueBookingRepository;
import com.feibaodian.backend.service.AdminAccess;
import com.feibaodian.backend.service.UserFeedbackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AdminTodoController {
    private final AdminAccess access;
    private final UserFeedbackService feedback;
    private final ChildrenAssistanceApplicationRepository children;
    private final ElderlyAppointmentRepository elderly;
    private final VenueBookingRepository venues;
    private final HousekeepingBookingRepository housekeeping;
    private final JobApplicationRepository jobs;
    private final InsuranceClaimRepository claims;
    private final AdminUserRepository admins;
    private final JdbcTemplate jdbc;

    @GetMapping("/admin/dashboard/todos")
    public ApiResponse<TodoSummary> todos(@RequestHeader("Authorization") String authorization,
                                         @RequestAttribute("userId") Long userId) {
        AdminUser admin = access.requireActive(authorization, userId);
        Map<String, Long> counts = new HashMap<>();
        Map<String, Long> feedbackStatuses = read("反馈状态", feedback::getStatusStatistics);
        counts.put("feedback", feedbackStatuses == null ? null : UserFeedbackRepository.OPEN_STATUSES.stream()
                .mapToLong(status -> feedbackStatuses.getOrDefault(status.name(), 0L)).sum());
        counts.put("children", read("儿童援助", () -> children.countByStatusIn(ChildrenAssistanceApplicationRepository.REVIEW_STATUSES)));
        counts.put("elderly", read("养老预约", () -> elderly.countByStatus(ElderlyAppointment.AppointmentStatus.PENDING)));
        counts.put("venue", read("场馆预订", () -> venues.countByStatus(VenueBooking.BookingStatus.PENDING)));
        counts.put("housekeeping", read("家政预约", () -> housekeeping.countByStatus(HousekeepingBooking.BookingStatus.PENDING)));
        counts.put("recruitment", read("求职申请", () -> jobs.countByStatus(JobApplication.ApplicationStatus.PENDING)));
        counts.put("insurance", read("保险理赔", () -> claims.countByStatusIn(InsuranceClaimRepository.REVIEW_STATUSES)));
        counts.put("investmentConsultations", read("投资咨询", () ->
                jdbc.queryForObject("SELECT COUNT(*) FROM investment_consultations WHERE status = 'PENDING'", Long.class)));
        counts.put("investmentArticles", read("招商信息", () ->
                jdbc.queryForObject("SELECT COUNT(*) FROM investment_articles WHERE status = 'PENDING'", Long.class)));
        counts.put("industryDispatch", read("农机调度", () ->
                jdbc.queryForObject("SELECT COUNT(*) FROM industry_entry WHERE kind = ? AND state = ?",
                        Long.class, "农机调度", "待调度")));
        if (admin.getRole() == AdminUser.Role.SUPER_ADMIN) {
            counts.put("adminAccounts", read("管理员审批", () -> admins.countByStatus(AdminUser.Status.PENDING)));
        }
        return ApiResponse.success(new TodoSummary(counts, feedbackStatuses));
    }

    private static <T> T read(String name, Supplier<T> query) {
        try {
            return query.get();
        } catch (DataAccessException e) {
            log.warn("读取{}待办数据失败：{}", name, e.getMessage());
            return null;
        }
    }

    public record TodoSummary(Map<String, Long> counts, Map<String, Long> feedbackStatuses) {}
}
