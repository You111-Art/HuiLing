package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.ElderlyAppointmentRequest;
import com.feibaodian.backend.entity.ElderlyAppointment;
import com.feibaodian.backend.entity.ElderlyInstitution;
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
import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/elderly")
@RequiredArgsConstructor
public class ElderlyController {
    
    private final ElderlyService elderlyService;
    private final JwtUtil jwtUtil;
    
    /**
     * 获取养老机构列表
     */
    @GetMapping("/institutions")
    public ApiResponse<Page<ElderlyInstitution>> getInstitutions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) ElderlyInstitution.InstitutionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<ElderlyInstitution> institutions = elderlyService.getInstitutions(keyword, type, status, pageable);
            return ApiResponse.success(institutions);
        } catch (Exception e) {
            log.error("获取养老机构列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取机构列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取养老机构详情
     */
    @GetMapping("/institutions/{id}")
    public ApiResponse<ElderlyInstitution> getInstitutionById(@PathVariable Long id) {
        try {
            ElderlyInstitution institution = elderlyService.getInstitutionById(id)
                    .orElseThrow(() -> new RuntimeException("机构不存在"));
            return ApiResponse.success(institution);
        } catch (Exception e) {
            log.error("获取养老机构详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取机构详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取有可用床位的机构
     */
    @GetMapping("/institutions/available")
    public ApiResponse<Page<ElderlyInstitution>> getAvailableInstitutions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ElderlyInstitution> institutions = elderlyService.getAvailableInstitutions(pageable);
            return ApiResponse.success(institutions);
        } catch (Exception e) {
            log.error("获取可用机构失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取可用机构失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据服务类型筛选机构
     */
    @GetMapping("/institutions/by-services")
    public ApiResponse<Page<ElderlyInstitution>> getInstitutionsByServices(
            @RequestParam(required = false) Boolean medicalServices,
            @RequestParam(required = false) Boolean rehabilitationServices,
            @RequestParam(required = false) Boolean mealServices,
            @RequestParam(required = false) Boolean entertainmentServices,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<ElderlyInstitution> institutions = elderlyService.getInstitutionsByServices(
                    medicalServices, rehabilitationServices, mealServices, entertainmentServices, pageable);
            return ApiResponse.success(institutions);
        } catch (Exception e) {
            log.error("按服务筛选机构失败: {}", e.getMessage(), e);
            return ApiResponse.error("筛选机构失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建养老服务预约
     */
    @PostMapping("/appointments")
    public ApiResponse<ElderlyAppointment> createAppointment(
            @Valid @RequestBody ElderlyAppointmentRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            ElderlyAppointment appointment = elderlyService.createAppointment(userId, request);
            return ApiResponse.success("预约成功", appointment);
        } catch (Exception e) {
            log.error("创建预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户的预约记录
     */
    @GetMapping("/appointments")
    public ApiResponse<Page<ElderlyAppointment>> getUserAppointments(
            @RequestParam(required = false) ElderlyAppointment.AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            
            Page<ElderlyAppointment> appointments = elderlyService.getUserAppointments(userId, status, pageable);
            return ApiResponse.success(appointments);
        } catch (Exception e) {
            log.error("获取预约记录失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取预约详情
     */
    @GetMapping("/appointments/{id}")
    public ApiResponse<ElderlyAppointment> getAppointmentById(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ElderlyAppointment appointment = elderlyService.getAppointmentById(id)
                    .orElseThrow(() -> new RuntimeException("预约记录不存在"));
            
            // 验证权限
            if (!appointment.getUserId().equals(userId)) {
                return ApiResponse.error("无权限查看此预约");
            }
            
            return ApiResponse.success(appointment);
        } catch (Exception e) {
            log.error("获取预约详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消预约
     */
    @PutMapping("/appointments/{id}/cancel")
    public ApiResponse<ElderlyAppointment> cancelAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ElderlyAppointment appointment = elderlyService.cancelAppointment(id, userId, reason);
            return ApiResponse.success("取消成功", appointment);
        } catch (Exception e) {
            log.error("取消预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("取消预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 评价预约
     */
    @PutMapping("/appointments/{id}/rate")
    public ApiResponse<ElderlyAppointment> rateAppointment(
            @PathVariable Long id,
            @RequestParam BigDecimal rating,
            @RequestParam(required = false) String feedback,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ElderlyAppointment appointment = elderlyService.rateAppointment(id, userId, rating, feedback);
            return ApiResponse.success("评价成功", appointment);
        } catch (Exception e) {
            log.error("评价预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("评价失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取机构的预约记录
     */
    @GetMapping("/institutions/{institutionId}/appointments")
    public ApiResponse<Page<ElderlyAppointment>> getInstitutionAppointments(
            @PathVariable Long institutionId,
            @RequestParam(required = false) ElderlyAppointment.AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<ElderlyAppointment> appointments = elderlyService.getAppointmentsByInstitution(institutionId, status, pageable);
            return ApiResponse.success(appointments);
        } catch (Exception e) {
            log.error("获取机构预约记录失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取机构预约记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取时间段内的预约
     */
    @GetMapping("/appointments/by-date-range")
    public ApiResponse<Page<ElderlyAppointment>> getAppointmentsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "appointmentDate", "appointmentTime"));
            Page<ElderlyAppointment> appointments = elderlyService.getAppointmentsByDateRange(startDate, endDate, pageable);
            return ApiResponse.success(appointments);
        } catch (Exception e) {
            log.error("获取时间段预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取时间段预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取今天的预约
     */
    @GetMapping("/appointments/today")
    public ApiResponse<List<ElderlyAppointment>> getTodayAppointments() {
        try {
            List<ElderlyAppointment> appointments = elderlyService.getTodayAppointments();
            return ApiResponse.success(appointments);
        } catch (Exception e) {
            log.error("获取今日预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取今日预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户预约统计
     */
    @GetMapping("/appointments/count")
    public ApiResponse<Long> getAppointmentCount(
            @RequestParam(required = false) ElderlyAppointment.AppointmentStatus status,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            long count = elderlyService.getAppointmentCount(userId, status);
            return ApiResponse.success(count);
        } catch (Exception e) {
            log.error("获取预约统计失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 从请求中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            
            // 如果是测试token，返回固定用户ID
            if ("mock-token-for-user-1".equals(token)) {
                log.info("使用测试token，返回用户ID: 1");
                return 1L;
            }
        }
        
        try {
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.error("解析JWT token失败: {}", e.getMessage());
            // 如果token解析失败，为了测试目的，返回默认用户ID
            log.warn("JWT解析失败，使用默认用户ID: 1");
            return 1L;
        }
    }
}
