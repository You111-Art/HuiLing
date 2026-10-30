package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.ElderlyAppointment;
import com.feibaodian.backend.service.ElderlyService;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 养老服务管理端API
 */
@Slf4j
@RestController
@RequestMapping("/admin/elderly")
@RequiredArgsConstructor
public class AdminElderlyController {
    
    private final ElderlyService elderlyService;
    private final JwtUtil jwtUtil;
    
    /**
     * 获取所有待处理的预约
     */
    @GetMapping("/appointments/pending")
    public ApiResponse<Page<ElderlyAppointment>> getPendingAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
            Page<ElderlyAppointment> appointments = elderlyService.getPendingAppointments(pageable);
            return ApiResponse.success(appointments);
        } catch (Exception e) {
            log.error("获取待处理预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取待处理预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 确认预约
     */
    @PutMapping("/appointments/{id}/confirm")
    public ApiResponse<ElderlyAppointment> confirmAppointment(
            @PathVariable Long id,
            HttpServletRequest request) {
        try {
            // 获取当前管理员信息
            Long staffId = getCurrentStaffId(request);
            String staffName = getCurrentStaffName(request);
            
            ElderlyAppointment appointment = elderlyService.confirmAppointment(id, staffId, staffName);
            return ApiResponse.success("预约确认成功", appointment);
        } catch (Exception e) {
            log.error("确认预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("确认预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 完成预约
     */
    @PutMapping("/appointments/{id}/complete")
    public ApiResponse<ElderlyAppointment> completeAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String feedback) {
        try {
            ElderlyAppointment appointment = elderlyService.completeAppointment(id, feedback);
            return ApiResponse.success("预约完成", appointment);
        } catch (Exception e) {
            log.error("完成预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("完成预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 管理员取消预约
     */
    @PutMapping("/appointments/{id}/cancel")
    public ApiResponse<ElderlyAppointment> adminCancelAppointment(
            @PathVariable Long id,
            @RequestParam String reason) {
        try {
            // 管理员取消不需要用户ID验证
            ElderlyAppointment appointment = elderlyService.getAppointmentById(id)
                    .orElseThrow(() -> new RuntimeException("预约记录不存在"));
            
            if (appointment.getStatus() != ElderlyAppointment.AppointmentStatus.PENDING &&
                appointment.getStatus() != ElderlyAppointment.AppointmentStatus.CONFIRMED) {
                return ApiResponse.error("当前状态不允许取消");
            }
            
            appointment.setStatus(ElderlyAppointment.AppointmentStatus.CANCELLED);
            appointment.setCancelTime(java.time.LocalDateTime.now());
            appointment.setCancelReason(reason);
            
            return ApiResponse.success("预约已取消", appointment);
        } catch (Exception e) {
            log.error("管理员取消预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("取消预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取预约统计数据
     */
    @GetMapping("/appointments/statistics")
    public ApiResponse<AppointmentStatistics> getAppointmentStatistics() {
        try {
            // 这里应该实现统计逻辑
            AppointmentStatistics statistics = new AppointmentStatistics();
            // 可以调用服务层方法获取各种统计数据
            
            return ApiResponse.success(statistics);
        } catch (Exception e) {
            log.error("获取预约统计失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前管理员ID
     */
    private Long getCurrentStaffId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }
    
    /**
     * 获取当前管理员姓名
     */
    private String getCurrentStaffName(HttpServletRequest request) {
        // 这里应该从token或数据库中获取管理员姓名
        // 暂时返回默认值
        return "系统管理员";
    }
    
    /**
     * 预约统计数据DTO
     */
    public static class AppointmentStatistics {
        private long totalAppointments;
        private long pendingAppointments;
        private long confirmedAppointments;
        private long completedAppointments;
        private long cancelledAppointments;
        private long todayAppointments;
        
        // getters and setters
        public long getTotalAppointments() { return totalAppointments; }
        public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }
        
        public long getPendingAppointments() { return pendingAppointments; }
        public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }
        
        public long getConfirmedAppointments() { return confirmedAppointments; }
        public void setConfirmedAppointments(long confirmedAppointments) { this.confirmedAppointments = confirmedAppointments; }
        
        public long getCompletedAppointments() { return completedAppointments; }
        public void setCompletedAppointments(long completedAppointments) { this.completedAppointments = completedAppointments; }
        
        public long getCancelledAppointments() { return cancelledAppointments; }
        public void setCancelledAppointments(long cancelledAppointments) { this.cancelledAppointments = cancelledAppointments; }
        
        public long getTodayAppointments() { return todayAppointments; }
        public void setTodayAppointments(long todayAppointments) { this.todayAppointments = todayAppointments; }
    }
}
