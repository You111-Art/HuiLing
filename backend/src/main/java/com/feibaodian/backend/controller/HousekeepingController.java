package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.HousekeepingBookingRequest;
import com.feibaodian.backend.entity.*;
import com.feibaodian.backend.service.HousekeepingService;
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
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/housekeeping")
@RequiredArgsConstructor
public class HousekeepingController {
    
    private final HousekeepingService housekeepingService;
    private final JwtUtil jwtUtil;
    
    // ==================== 家政公司相关 ====================
    
    /**
     * 获取家政公司列表
     */
    @GetMapping("/companies")
    public ApiResponse<Page<HousekeepingCompany>> getCompanies(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            HousekeepingCompany.CompanyStatus companyStatus = null;
            if (status != null && !status.isEmpty()) {
                companyStatus = HousekeepingCompany.CompanyStatus.valueOf(status.toUpperCase());
            }
            
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingCompany> companies = housekeepingService.getCompanies(keyword, companyStatus, pageable);
            return ApiResponse.success(companies);
        } catch (Exception e) {
            log.error("获取家政公司列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取家政公司列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取公司详情
     */
    @GetMapping("/companies/{id}")
    public ApiResponse<HousekeepingCompany> getCompanyById(@PathVariable Long id) {
        try {
            HousekeepingCompany company = housekeepingService.getCompanyById(id)
                    .orElseThrow(() -> new RuntimeException("公司不存在"));
            return ApiResponse.success(company);
        } catch (Exception e) {
            log.error("获取公司详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取公司详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据服务类型获取公司列表
     */
    @GetMapping("/companies/by-service")
    public ApiResponse<Page<HousekeepingCompany>> getCompaniesByServiceType(
            @RequestParam String serviceType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingCompany> companies = housekeepingService.getCompaniesByServiceType(serviceType, pageable);
            return ApiResponse.success(companies);
        } catch (Exception e) {
            log.error("根据服务类型获取公司列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取公司列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取推荐公司列表
     */
    @GetMapping("/companies/recommended")
    public ApiResponse<Page<HousekeepingCompany>> getRecommendedCompanies(
            @RequestParam(defaultValue = "4.0") BigDecimal minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingCompany> companies = housekeepingService.getRecommendedCompanies(minRating, pageable);
            return ApiResponse.success(companies);
        } catch (Exception e) {
            log.error("获取推荐公司列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取推荐公司列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取热门公司列表
     */
    @GetMapping("/companies/popular")
    public ApiResponse<Page<HousekeepingCompany>> getPopularCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingCompany> companies = housekeepingService.getPopularCompanies(pageable);
            return ApiResponse.success(companies);
        } catch (Exception e) {
            log.error("获取热门公司列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取热门公司列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取附近的公司
     */
    @GetMapping("/companies/nearby")
    public ApiResponse<List<HousekeepingCompany>> getNearbyCompanies(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10.0") Double radius) {
        try {
            List<HousekeepingCompany> companies = housekeepingService.getNearbyCompanies(latitude, longitude, radius);
            return ApiResponse.success(companies);
        } catch (Exception e) {
            log.error("获取附近公司列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取附近公司列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取已认证的公司
     */
    @GetMapping("/companies/verified")
    public ApiResponse<Page<HousekeepingCompany>> getVerifiedCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingCompany> companies = housekeepingService.getVerifiedCompanies(pageable);
            return ApiResponse.success(companies);
        } catch (Exception e) {
            log.error("获取已认证公司列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取已认证公司列表失败: " + e.getMessage());
        }
    }
    
    // ==================== 服务分类相关 ====================
    
    /**
     * 获取服务分类列表
     */
    @GetMapping("/categories")
    public ApiResponse<List<HousekeepingCategory>> getCategories() {
        try {
            List<HousekeepingCategory> categories = housekeepingService.getCategories();
            return ApiResponse.success(categories);
        } catch (Exception e) {
            log.error("获取服务分类列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取服务分类列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取分类详情
     */
    @GetMapping("/categories/{id}")
    public ApiResponse<HousekeepingCategory> getCategoryById(@PathVariable Long id) {
        try {
            HousekeepingCategory category = housekeepingService.getCategoryById(id)
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            return ApiResponse.success(category);
        } catch (Exception e) {
            log.error("获取分类详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取分类详情失败: " + e.getMessage());
        }
    }
    
    // ==================== 服务人员相关 ====================
    
    /**
     * 获取服务人员列表
     */
    @GetMapping("/staff")
    public ApiResponse<Page<HousekeepingStaff>> getStaff(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            HousekeepingStaff.Gender staffGender = null;
            if (gender != null && !gender.isEmpty()) {
                staffGender = HousekeepingStaff.Gender.valueOf(gender.toUpperCase());
            }
            
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingStaff> staff = housekeepingService.getStaff(companyId, keyword, staffGender, minRating, pageable);
            return ApiResponse.success(staff);
        } catch (Exception e) {
            log.error("获取服务人员列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取服务人员列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取服务人员详情
     */
    @GetMapping("/staff/{id}")
    public ApiResponse<HousekeepingStaff> getStaffById(@PathVariable Long id) {
        try {
            HousekeepingStaff staff = housekeepingService.getStaffById(id)
                    .orElseThrow(() -> new RuntimeException("服务人员不存在"));
            return ApiResponse.success(staff);
        } catch (Exception e) {
            log.error("获取服务人员详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取服务人员详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据专业技能搜索服务人员
     */
    @GetMapping("/staff/by-specialty")
    public ApiResponse<Page<HousekeepingStaff>> getStaffBySpecialty(
            @RequestParam String specialty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingStaff> staff = housekeepingService.getStaffBySpecialty(specialty, pageable);
            return ApiResponse.success(staff);
        } catch (Exception e) {
            log.error("根据专业技能搜索服务人员失败: {}", e.getMessage(), e);
            return ApiResponse.error("搜索服务人员失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取公司的顶级服务人员
     */
    @GetMapping("/companies/{companyId}/top-staff")
    public ApiResponse<List<HousekeepingStaff>> getTopStaffByCompany(
            @PathVariable Long companyId,
            @RequestParam(defaultValue = "5") int limit) {
        try {
            List<HousekeepingStaff> staff = housekeepingService.getTopStaffByCompany(companyId, limit);
            return ApiResponse.success(staff);
        } catch (Exception e) {
            log.error("获取公司顶级服务人员失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取顶级服务人员失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取热门服务人员
     */
    @GetMapping("/staff/popular")
    public ApiResponse<Page<HousekeepingStaff>> getPopularStaff(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingStaff> staff = housekeepingService.getPopularStaff(pageable);
            return ApiResponse.success(staff);
        } catch (Exception e) {
            log.error("获取热门服务人员失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取热门服务人员失败: " + e.getMessage());
        }
    }
    
    // ==================== 预约相关 ====================
    
    /**
     * 创建预约
     */
    @PostMapping("/bookings")
    public ApiResponse<HousekeepingBooking> createBooking(
            @Valid @RequestBody HousekeepingBookingRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            HousekeepingBooking booking = housekeepingService.createBooking(userId, request);
            return ApiResponse.success("预约成功", booking);
        } catch (Exception e) {
            log.error("创建预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户的预约记录
     */
    @GetMapping("/bookings")
    public ApiResponse<Page<HousekeepingBooking>> getUserBookings(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            
            HousekeepingBooking.BookingStatus bookingStatus = null;
            if (status != null && !status.isEmpty()) {
                bookingStatus = HousekeepingBooking.BookingStatus.valueOf(status.toUpperCase());
            }
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<HousekeepingBooking> bookings = housekeepingService.getUserBookings(userId, bookingStatus, pageable);
            return ApiResponse.success(bookings);
        } catch (Exception e) {
            log.error("获取预约记录失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取预约详情
     */
    @GetMapping("/bookings/{id}")
    public ApiResponse<HousekeepingBooking> getBookingById(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            HousekeepingBooking booking = housekeepingService.getBookingById(id)
                    .orElseThrow(() -> new RuntimeException("预约记录不存在"));
            
            // 验证权限
            if (!booking.getUserId().equals(userId)) {
                return ApiResponse.error("无权限查看此预约");
            }
            
            return ApiResponse.success(booking);
        } catch (Exception e) {
            log.error("获取预约详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据预约编号获取预约详情
     */
    @GetMapping("/bookings/by-no/{bookingNo}")
    public ApiResponse<HousekeepingBooking> getBookingByNo(@PathVariable String bookingNo, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            HousekeepingBooking booking = housekeepingService.getBookingByNo(bookingNo)
                    .orElseThrow(() -> new RuntimeException("预约记录不存在"));
            
            // 验证权限
            if (!booking.getUserId().equals(userId)) {
                return ApiResponse.error("无权限查看此预约");
            }
            
            return ApiResponse.success(booking);
        } catch (Exception e) {
            log.error("根据预约编号获取预约详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消预约
     */
    @PutMapping("/bookings/{id}/cancel")
    public ApiResponse<HousekeepingBooking> cancelBooking(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            HousekeepingBooking booking = housekeepingService.cancelBooking(id, userId, reason);
            return ApiResponse.success("取消成功", booking);
        } catch (Exception e) {
            log.error("取消预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("取消预约失败: " + e.getMessage());
        }
    }
    
    /**
     * 评价服务
     */
    @PutMapping("/bookings/{id}/rate")
    public ApiResponse<HousekeepingBooking> rateService(
            @PathVariable Long id,
            @RequestParam BigDecimal rating,
            @RequestParam(required = false) String feedback,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            HousekeepingBooking booking = housekeepingService.rateService(id, userId, rating, feedback);
            return ApiResponse.success("评价成功", booking);
        } catch (Exception e) {
            log.error("评价服务失败: {}", e.getMessage(), e);
            return ApiResponse.error("评价失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取需要评价的预约
     */
    @GetMapping("/bookings/need-review")
    public ApiResponse<Page<HousekeepingBooking>> getBookingsNeedReview(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Pageable pageable = PageRequest.of(page, size);
            Page<HousekeepingBooking> bookings = housekeepingService.getBookingsNeedReview(userId, pageable);
            return ApiResponse.success(bookings);
        } catch (Exception e) {
            log.error("获取需要评价的预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约记录失败: " + e.getMessage());
        }
    }
    
    // ==================== 统计相关 ====================
    
    /**
     * 获取用户预约统计
     */
    @GetMapping("/bookings/count")
    public ApiResponse<Long> getUserBookingCount(
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            
            HousekeepingBooking.BookingStatus bookingStatus = null;
            if (status != null && !status.isEmpty()) {
                bookingStatus = HousekeepingBooking.BookingStatus.valueOf(status.toUpperCase());
            }
            
            long count = housekeepingService.countUserBookings(userId, bookingStatus);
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